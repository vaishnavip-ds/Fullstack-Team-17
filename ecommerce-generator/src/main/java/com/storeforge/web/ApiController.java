package com.storeforge.web;

import com.storeforge.core.*;
import com.storeforge.generation.*;
import com.storeforge.repo.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
  private final ModuleCatalog catalog;
  private final BuildService builds;
  private final GenerationService generation;
  private final BuildRepository repository;
  private final GenerationJobRepository jobs;

  public ApiController(
      ModuleCatalog c,
      BuildService b,
      GenerationService g,
      BuildRepository r,
      GenerationJobRepository j) {
    catalog = c;
    builds = b;
    generation = g;
    repository = r;
    jobs = j;
  }

  @GetMapping("/modules")
  Object modules() {
    return catalog.list();
  }

  @PostMapping("/resolve")
  Object resolve(@RequestBody java.util.List<String> modules) {
    return catalog.resolve(modules);
  }

  @PostMapping("/builds")
  ResponseEntity<?> create(@RequestBody BuildService.Request request) {
    var b = builds.create(request);
    return ResponseEntity.created(java.net.URI.create("/api/builds/" + b.id)).body(b);
  }

  @GetMapping("/builds/{id}")
  Object get(@PathVariable Long id) {
    return builds.get(id);
  }

  @PostMapping("/builds/{id}/generate")
  Object generate(@PathVariable Long id) {
    return generation.generate(id);
  }

  @GetMapping("/builds/{id}/zip")
  ResponseEntity<byte[]> zip(@PathVariable Long id) {
    var a = generation.artifact(id);
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType("application/zip"))
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            ContentDisposition.attachment().filename(a.filename).build().toString())
        .header("X-Artifact-SHA256", a.sha256)
        .body(a.content);
  }

  @GetMapping("/admin/builds")
  Object all() {
    return repository.findAll();
  }

  @GetMapping("/admin/jobs")
  Object jobs() {
    return jobs.findAll();
  }

  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<?> invalid(IllegalArgumentException e) {
    return ResponseEntity.badRequest().body(java.util.Map.of("message", e.getMessage()));
  }
}
