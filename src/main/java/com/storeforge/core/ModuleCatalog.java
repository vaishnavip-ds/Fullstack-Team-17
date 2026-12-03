package com.storeforge.core;

import com.storeforge.repo.*;
import java.util.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
public class ModuleCatalog {
  public record Dependency(String module, String reason) {}

  public record Entry(String id, String title, String description, List<Dependency> dependencies) {}

  public record Resolution(
      List<String> requested, List<String> resolved, Map<String, List<String>> reasons) {}

  private static Dependency d(String m, String r) {
    return new Dependency(m, r);
  }

  private final List<Entry> entries =
      List.of(
          new Entry("products", "Products", "Catalog, stock and product details", List.of()),
          new Entry(
              "accounts", "Accounts", "Database-backed sign in and two demo roles", List.of()),
          new Entry(
              "cart",
              "Cart",
              "Session cart with quantity and stock checks",
              List.of(d("products", "Cart lines need product prices and stock."))),
          new Entry(
              "orders",
              "Orders",
              "Persistent orders and line-item price snapshots",
              List.of(
                  d("cart", "Orders are created from validated cart contents."),
                  d("accounts", "Order history belongs to an authenticated customer."))),
          new Entry(
              "checkout",
              "Checkout",
              "Transactional mock payment and stock deduction",
              List.of(d("orders", "Checkout creates a persistent order."))),
          new Entry(
              "admin",
              "Admin",
              "Role-protected product management",
              List.of(
                  d("products", "Admin maintains the product catalog."),
                  d("accounts", "Admin access requires an authenticated administrator."))));

  public ModuleCatalog() {}

  public List<Entry> list() {
    return entries;
  }

  public Resolution resolve(Collection<String> modules) {
    if (modules == null || modules.isEmpty())
      throw new IllegalArgumentException("Select at least one module.");
    var requested = new LinkedHashSet<>(modules);
    var resolved = new LinkedHashSet<String>();
    var reasons = new LinkedHashMap<String, List<String>>();
    for (String id : requested) visit(id, resolved, reasons, new HashSet<>());
    return new Resolution(List.copyOf(requested), List.copyOf(resolved), reasons);
  }

  private void visit(
      String id, Set<String> done, Map<String, List<String>> reasons, Set<String> stack) {
    var e =
        list().stream()
            .filter(x -> x.id().equals(id))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown module: " + id));
    if (!stack.add(id)) throw new IllegalStateException("Dependency cycle: " + id);
    for (var dep : e.dependencies()) {
      reasons.computeIfAbsent(dep.module(), k -> new ArrayList<>());
      String why = id + ": " + dep.reason();
      if (!reasons.get(dep.module()).contains(why)) reasons.get(dep.module()).add(why);
      if (!done.contains(dep.module())) visit(dep.module(), done, reasons, stack);
    }
    stack.remove(id);
    done.add(id);
  }

  @Bean
  ApplicationRunner seedCatalog(ModuleRepository modules, ModuleDependencyRepository deps) {
    return args -> {
      deps.deleteAll();
      modules.deleteAll();
      for (var e : list()) {
        var m = new com.storeforge.model.Module();
        m.code = e.id();
        m.title = e.title();
        m.description = e.description();
        modules.save(m);
        for (var d : e.dependencies()) {
          var row = new com.storeforge.model.ModuleDependency();
          row.moduleCode = e.id();
          row.prerequisite = d.module();
          row.reason = d.reason();
          deps.save(row);
        }
      }
    };
  }
}
