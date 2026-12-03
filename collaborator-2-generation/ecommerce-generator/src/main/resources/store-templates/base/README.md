# @@PROJECT@@
Generated Spring Boot storefront. Modules: @@MODULES@@.

## Run
Requires JDK 17 or later and Maven 3.6.3 or later with internet on first build.
```
mvn clean test
mvn spring-boot:run
```
Open http://127.0.0.1:8081. Stop with Ctrl+C. Data lives in `data/`; deleting it resets the demo.
Set PORT=8082 to change ports, and DB_URL / DB_USER / DB_PASSWORD to override the database.

## Demo (when checkout is selected)
1. Browse `/products`, open a product, add to cart and change its quantity.
2. Sign in as `buyer` / `buyer-demo-123`.
3. Open `/checkout`, enter a shipping address and select approve or decline.
4. Approve creates a paid order, decrements stock, clears the cart and opens the receipt.
5. View `/orders`. Sign in as `admin` / `admin-demo-123` for `/admin` if selected.

This is a local demo. Payment is simulated; do not enter card information.
Accounts uses BCrypt passwords, server sessions and CSRF-protected forms. Admin routes require ADMIN.
Order totals and stock are validated on the server with pessimistic database locks.
No email, live payment integration, tax, shipping rates, production migration setup, or password reset is included.
Change demo credentials and configure HTTPS, database migrations, durable sessions and production secrets before deployment.
