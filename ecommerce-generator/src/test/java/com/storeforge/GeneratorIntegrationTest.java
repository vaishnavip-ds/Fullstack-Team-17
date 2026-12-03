package com.storeforge;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.storeforge.core.*;
import com.storeforge.generation.*;
import com.storeforge.repo.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:generator;DB_CLOSE_DELAY=-1",
      "spring.jpa.hibernate.ddl-auto=create-drop"
    })
@AutoConfigureMockMvc
class GeneratorIntegrationTest {
  @Autowired ModuleCatalog catalog;
  @Autowired BuildService builds;
  @Autowired GenerationService generation;
  @Autowired ProjectRenderer renderer;
  @Autowired MockMvc mvc;

  @Test
  void dependenciesAndValidation() {
    var result = catalog.resolve(List.of("checkout"));
    assertEquals(
        Set.of("products", "accounts", "cart", "orders", "checkout"),
        Set.copyOf(result.resolved()));
    assertTrue(result.reasons().get("products").get(0).contains("prices"));
    assertThrows(IllegalArgumentException.class, () -> catalog.resolve(List.of()));
    assertThrows(IllegalArgumentException.class, () -> catalog.resolve(List.of("bogus")));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            builds.create(
                new BuildService.Request("../../bad", "com.example.store", List.of("cart"))));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            builds.create(
                new BuildService.Request("my-store", "com.class.store", List.of("cart"))));
  }

  @Test
  void apiAndCsrf() throws Exception {
    mvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string(org.hamcrest.Matchers.containsString("StoreForge")));
    mvc.perform(get("/api/modules"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(6));
    mvc.perform(post("/api/builds").contentType("application/json").content("{}"))
        .andExpect(status().isForbidden());
    mvc.perform(
            post("/api/builds")
                .with(csrf())
                .contentType("application/json")
                .content(
                    "{\"projectName\":\"demo\",\"packageName\":\"com.example.demo\",\"modules\":[\"checkout\"]}"))
        .andExpect(status().isCreated());
    mvc.perform(
            post("/api/builds")
                .with(csrf())
                .contentType("application/json")
                .content(
                    "{\"projectName\":\"bad\",\"packageName\":\"invalid\",\"modules\":[\"invalid\"]}"))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/admin/builds")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/builds/999999/zip")).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  void adminCanInspect() throws Exception {
    mvc.perform(get("/api/admin/jobs")).andExpect(status().isOk());
  }

  @Test
  void allCombinationsRenderWithoutPlaceholders() throws Exception {
    var ids = catalog.list().stream().map(ModuleCatalog.Entry::id).toList();
    for (int mask = 1; mask < 64; mask++) {
      var selected = new ArrayList<String>();
      for (int i = 0; i < 6; i++) if ((mask & (1 << i)) != 0) selected.add(ids.get(i));
      var b =
          builds.create(new BuildService.Request("combo-" + mask, "com.example.store", selected));
      byte[] bytes = renderer.render(b);
      var files = unzip(bytes);
      assertTrue(files.containsKey("combo-" + mask + "/pom.xml"));
      assertTrue(files.containsKey("combo-" + mask + "/.gitignore"));
      for (var e : files.entrySet()) {
        assertFalse(e.getKey().contains(".."));
        assertFalse(e.getValue().contains("@@"), e.getKey());
      }
      assertEquals(
          b.resolved.contains("accounts"),
          files.keySet().stream().anyMatch(k -> k.endsWith("Account.java")));
    }
  }

  @Test
  void generatedArtifactAndExport() throws Exception {
    var b =
        builds.create(
            new BuildService.Request(
                "demo-store",
                "com.example.store",
                catalog.list().stream().map(ModuleCatalog.Entry::id).toList()));
    assertEquals("SUCCEEDED", generation.generate(b.id).status);
    var artifact = generation.artifact(b.id);
    assertEquals(64, artifact.sha256.length());
    assertTrue(artifact.content.length > 1000);
    mvc.perform(get("/api/builds/" + b.id + "/zip"))
        .andExpect(status().isOk())
        .andExpect(header().string("Content-Type", "application/zip"));
    Path dir = Path.of("target/generated-demo");
    for (var e : unzip(artifact.content).entrySet()) {
      Path p = dir.resolve(e.getKey());
      Files.createDirectories(p.getParent());
      Files.writeString(p, e.getValue());
    }
  }

  private Map<String, String> unzip(byte[] bytes) throws Exception {
    var files = new TreeMap<String, String>();
    try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8)) {
      ZipEntry e;
      while ((e = zip.getNextEntry()) != null)
        files.put(e.getName(), new String(zip.readAllBytes(), StandardCharsets.UTF_8));
    }
    return files;
  }
}
