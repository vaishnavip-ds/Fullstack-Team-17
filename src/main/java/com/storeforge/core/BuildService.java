package com.storeforge.core;

import com.storeforge.model.Build;
import com.storeforge.repo.BuildRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BuildService {
  private final BuildRepository builds;
  private final ModuleCatalog catalog;

  public record Request(String projectName, String packageName, java.util.List<String> modules) {}

  public BuildService(BuildRepository b, ModuleCatalog c) {
    builds = b;
    catalog = c;
  }

  public Build create(Request request) {
    if (request.projectName() == null || !request.projectName().matches("[a-z][a-z0-9-]{2,49}"))
      throw new IllegalArgumentException(
          "Project name must be 3–50 lowercase letters, digits or hyphens, starting with a"
              + " letter.");
    String p = request.packageName();
    if (p == null || p.length() > 150 || !p.matches("[a-z][a-z0-9]*(\\.[a-z][a-z0-9]*)+"))
      throw new IllegalArgumentException("Use a lowercase Java package such as com.example.store.");
    var keywords =
        java.util.Set.of(
            "abstract",
            "assert",
            "boolean",
            "break",
            "byte",
            "case",
            "catch",
            "char",
            "class",
            "const",
            "continue",
            "default",
            "do",
            "double",
            "else",
            "enum",
            "extends",
            "final",
            "finally",
            "float",
            "for",
            "goto",
            "if",
            "implements",
            "import",
            "instanceof",
            "int",
            "interface",
            "long",
            "native",
            "new",
            "package",
            "private",
            "protected",
            "public",
            "return",
            "short",
            "static",
            "strictfp",
            "super",
            "switch",
            "synchronized",
            "this",
            "throw",
            "throws",
            "transient",
            "try",
            "void",
            "volatile",
            "while",
            "true",
            "false",
            "null",
            "var",
            "record",
            "sealed",
            "permits",
            "yield",
            "_ ");
    for (String segment : p.split("\\."))
      if (keywords.contains(segment))
        throw new IllegalArgumentException("Java keywords cannot be package segments.");
    var resolution = catalog.resolve(request.modules());
    var b = new Build();
    b.projectName = request.projectName();
    b.packageName = p;
    b.requested = String.join(",", resolution.requested());
    b.resolved = String.join(",", resolution.resolved());
    return builds.save(b);
  }

  public Build get(Long id) {
    return builds
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Build not found"));
  }
}
