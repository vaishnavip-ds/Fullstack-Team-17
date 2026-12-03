package com.storeforge.generation;

import com.storeforge.model.Build;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

@Service
public class ProjectRenderer {
  public byte[] render(Build build) throws IOException {
    var selected = new HashSet<>(Arrays.asList(build.resolved.split(",")));
    var files = new TreeMap<String, String>();
    var resolver = new PathMatchingResourcePatternResolver();
    // Each manifest line is a safe relative source path. No user-supplied archive paths.
    for (String module : concat(selected)) {
      var manifest = resolver.getResource("classpath:store-templates/" + module + "/manifest.txt");
      if (!manifest.exists()) throw new IOException("Missing template manifest for " + module);
      String manifestText;
      try (var input = manifest.getInputStream()) {
        manifestText = new String(input.readAllBytes(), StandardCharsets.UTF_8);
      }
      for (String path : manifestText.split("\\R")) {
        if (path.isBlank()) continue;
        var resource = resolver.getResource("classpath:store-templates/" + module + "/" + path);
        try (var input = resource.getInputStream()) {
          // Maven JAR packaging excludes .gitignore, so keep its source template under a neutral
          // name.
          String outputPath =
              path.equals("gitignore.template")
                  ? ".gitignore"
                  : path.replace("__PACKAGE__", build.packageName.replace('.', '/'));
          String content =
              new String(input.readAllBytes(), StandardCharsets.UTF_8)
                  .replace("@@PACKAGE@@", build.packageName)
                  .replace("@@PROJECT@@", build.projectName)
                  .replace("@@MODULES@@", String.join(",", selected.stream().sorted().toList()));
          files.put(outputPath, content);
        }
      }
    }
    // Accounts supplies the authenticated security configuration when enabled.
    if (selected.contains("accounts"))
      files.remove("src/main/java/" + build.packageName.replace('.', '/') + "/OpenSecurity.java");
    var bytes = new ByteArrayOutputStream();
    try (var zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
      for (var f : files.entrySet()) {
        var entry = new ZipEntry(build.projectName + "/" + f.getKey());
        entry.setTime(0);
        zip.putNextEntry(entry);
        zip.write(f.getValue().getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
      }
    }
    return bytes.toByteArray();
  }

  private List<String> concat(Set<String> selected) {
    var result = new ArrayList<String>();
    result.add("base");
    result.addAll(selected.stream().sorted().toList());
    return result;
  }
}
