# StoreForge — PS17 E-commerce Project Generator

A Spring Boot application that resolves e-commerce module dependencies, persists build configurations and jobs, and downloads runnable Maven storefronts. Includes Products, Accounts, Cart, Orders, Checkout and Admin. Java 17 source; Spring Boot 3.5.7; Spring MVC, Data JPA, Thymeleaf, Security, H2 and ZipOutputStream. No Node.js setup required.

## Start here
Install **JDK 17+** and **Maven 3.6.3+**. Internet is needed for the first Maven build.
```sh
mvn clean test
mvn spring-boot:run
```
Visit http://127.0.0.1:8080. Select modules, review prerequisite explanations and click Generate & download. Unzip the downloaded store in a different directory, then:
```sh
cd my-store
mvn clean test
mvn spring-boot:run
```
Open http://127.0.0.1:8081. On Windows the same Maven commands work in PowerShell. Both applications can run simultaneously. Use `mvn package` then `java -jar target/ecommerce-generator-1.0.0.jar` for a packaged generator.

## Demo script
1. Select Checkout and Admin. The UI explains why Products, Cart, Accounts and Orders are included.
2. Download and start the generated project. Browse products, view details, add two items and update quantities.
3. Sign in as **buyer / buyer-demo-123**. Go to Cart → checkout. Submit a shipping address and Approve payment.
4. Verify receipt, order history, cleared cart and reduced stock. Decline payment on a second attempt to verify no order or stock change.
5. Sign out; sign in as **admin / admin-demo-123**. Visit Admin to change price or stock. A buyer is forbidden from accessing Admin.

## Modules and prerequisites
| Module | Direct prerequisites | Reason |
| --- | --- | --- |
| Products | — | Catalog, details, prices and stock |
| Accounts | — | Database accounts and authenticated sessions |
| Cart | Products | Cart lines need product prices and stock |
| Orders | Cart, Accounts | Orders snapshot cart contents for a signed-in customer |
| Checkout | Orders | A successful mock payment persists an order |
| Admin | Products, Accounts | Authorized catalog management |

Dependency closure is automatic and returned with human-readable reasons. Unknown IDs, empty selections, invalid names and Java keyword package segments are rejected. Only selected modules plus prerequisites are rendered. Orders without Checkout provides history; placing orders requires Checkout. Accounts supplies two seeded demo users and sign-in, not self-registration.

## APIs
| Method | Route | Result |
| --- | --- | --- |
| GET | /api/modules | Module catalog and dependencies |
| POST | /api/resolve | JSON array of IDs → closure and reasons |
| POST | /api/builds | Save configuration; returns 201 + build ID |
| GET | /api/builds/{id} | Saved build |
| POST | /api/builds/{id}/generate | Synchronous generation job (SUCCEEDED / FAILED) |
| GET | /api/builds/{id}/zip | ZIP attachment with SHA-256 header |
| GET | /api/admin/builds | Admin-only build listing |
| GET | /api/admin/jobs | Admin-only job listing |

Create body:
```json
{"projectName":"my-store","packageName":"com.example.store","modules":["checkout","admin"]}
```
POST requests require the CSRF header and session cookie. The UI handles this. For scripts, run `python3 scripts/api_demo.py` while the generator is running; it uses only Python's standard library. Admin APIs use HTTP Basic: admin / admin-demo-123 by default. Set ADMIN_USER and ADMIN_PASSWORD to override.

## Persistence and generation
The generator persists **Build, Module, ModuleDependency, GenerationJob and Artifact** entities in a file H2 database at `data/generator`. Artifact ZIP bytes, filename and SHA-256 are stored in the database. Generation runs synchronously to keep the classroom project easy to run; job state is recorded before rendering and on success/failure. Re-generating replaces a build's artifact. Module catalog metadata is refreshed from the code catalog on startup. Build history remains.

Templates are grouped by module under `src/main/resources/store-templates/`. Manifests enumerate exact relative file paths. The renderer replaces three explicit markers and uses sorted ZIP entries. Generated projects contain controllers, services, JPA entities/repositories, Thymeleaf templates, sample data, tests, README and commented environment settings. Source ZIPs contain no binaries or downloaded dependencies.

Generated checkout recomputes totals on the server, snapshots prices, locks stock rows in ascending ID order and commits stock and order changes in one transaction. A checkout token and per-session lock prevent repeated submissions in a single local instance. Declines and validation failures do not mutate stock or orders. All modifying forms use CSRF protection. Passwords use BCrypt; admin routes require ADMIN. Orders are filtered by the authenticated owner.

## Configuration
Both applications bind to 127.0.0.1 by default. Environment variables:
- PORT: generator 8080, generated store 8081.
- BIND_ADDRESS: listening address.
- DB_URL, DB_USER, DB_PASSWORD: datasource settings (H2 dependencies included).
- ADMIN_USER, ADMIN_PASSWORD: generator admin API credentials.
Generated store accounts are seeded in AccountSecurity.java. Change their passwords in code before first start or reset the demo database after changing them. Never use the demo passwords for deployment.

## Verification
`mvn test` exercises validation, dependency closure, all 63 nonempty module selections, CSRF, admin authorization, ZIP content and artifact download. It also exports an all-module store to `target/generated-demo/demo-store` for deeper checks:
```sh
mvn test
mvn -f target/generated-demo/demo-store/pom.xml test
```
The generated CheckoutFlowTest checks approved/declined payments, insufficient stock, transaction rollback, immutable line prices, duplicate token handling, private order history and the browse → cart → checkout → receipt HTTP flow. AdminAccessTest checks role restrictions. Every generated variant includes a context startup test.

## Four collaborators
Read `COLLABORATION.md` for ownership and assembly. Use Git feature branches after assembly. Each part contains a disjoint set of application files, plus its own handoff README. All four parts are needed for the initial complete source project. A full-project ZIP is supplied as a convenience.

## Scope and limits
This is a local academic demo, not a production commerce platform. Payments are mock only: no card details, gateway calls or charges. No tax, shipping rates, registration, password reset, real fulfilment or email integration. H2 and automatic schema updates are chosen for setup simplicity. Production work would require migrations, HTTPS, managed secrets, shared sessions, stricter resource quotas and asynchronous durable generation jobs. The generator builder and its individual build URLs are public within the local app; use authentication/ownership before shared deployment. Do not expose it directly on the internet.

Spring Boot system requirements: https://docs.spring.io/spring-boot/3.5/system-requirements.html
