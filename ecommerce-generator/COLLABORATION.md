# Four-person collaboration plan

The four part ZIPs split the **source by ownership**, rather than cutting an archive into unreadable binary chunks. Each collaborator receives one part and can inspect their files. All four parts must be combined before running the application.

| Person | ZIP | Responsibility | Primary files |
| --- | --- | --- | --- |
| 1 | collaborator-1-core.zip | Module catalog, validation, dependency resolution, generator database | core/, model/, repo/ |
| 2 | collaborator-2-generation.zip | Rendering, ZIP packaging, artifact/job lifecycle, generated app foundations | generation/, store-templates/base/ |
| 3 | collaborator-3-storefront.zip | Generated commerce features and mock payment | store-templates/products, accounts, cart, orders, checkout, admin/ |
| 4 | collaborator-4-integration.zip | Generator UI, API integration, security, tests, documentation, build setup | web/, static/, templates/, tests, pom.xml, README, scripts/ |

## Assemble
Keep the four ZIPs and `assemble.py` together, then run:
```
python3 assemble.py
```
This verifies all four parts and their SHA-256 hashes, rejects duplicate/path-traversal entries and creates `ecommerce-generator/`. It refuses to overwrite an existing destination. Python 3 is required only for this helper. Alternatively extract all four ZIPs into the same folder using your archive manager; their `ecommerce-generator/` files are disjoint.

Then `cd ecommerce-generator`, `mvn clean test`, and `mvn spring-boot:run`.

## Git workflow after assembly
1. Person 4 creates the shared repository and commits the assembled baseline.
2. Each person creates a feature branch: `feature/core`, `feature/generation`, `feature/storefront`, or `feature/integration`.
3. Keep changes in the ownership area above. If an interface changes, coordinate first.
4. Submit pull requests and run generator tests plus generated-store tests before merging.

## Shared contracts
- Module IDs: products, accounts, cart, orders, checkout, admin. Person 1 owns dependency semantics.
- BuildService.Request is the JSON input contract: projectName, packageName, modules.
- ProjectRenderer consumes persisted Build.requested/resolved and returns ZIP bytes.
- GenerationService owns job status and artifacts. UI only downloads after SUCCEEDED.
- Template markers: @@PACKAGE@@, @@PROJECT@@, @@MODULES@@. `__PACKAGE__` is a path marker.
- Adding a generated file requires adding its path to its module's manifest.txt.
- Cross-module Java references must follow the catalog dependency graph.

## Suggested demo speaking roles
Person 1 explains module prerequisites and schema. Person 2 generates and downloads a store. Person 3 runs browse → cart → checkout → receipt and admin. Person 4 explains tests, security and setup.

These are starting assignments; names were not supplied. Rename Person 1–4 as needed.
