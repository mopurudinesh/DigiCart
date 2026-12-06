# Administrator workspace

The customer storefront has no admin switch or public admin registration link. Open **http://localhost:5173/admin/login** directly. A signed-in ADMIN is sent to `/admin/dashboard`; a customer account is denied by both the frontend route guard and the backend authorization rules. The admin API uses `/admin/**`; admin sign-in is `POST /api/auth/admin/login`.

## First administrator account

No default administrator or password is created. Customer signup always creates a CUSTOMER. To provision the first ADMIN on a local database, start MySQL and use the backend's existing database connection settings. In a PowerShell window, set these temporary process environment variables, start the backend once, then remove the variables and restart normally:

```powershell
cd C:\DigiCart\Backend
$env:SPRING_PROFILES_ACTIVE = 'database'
$env:DIGICART_ADMIN_BOOTSTRAP_ENABLED = 'true'
$env:DIGICART_ADMIN_BOOTSTRAP_FIRST_NAME = 'Store'
$env:DIGICART_ADMIN_BOOTSTRAP_LAST_NAME = 'Admin'
$env:DIGICART_ADMIN_BOOTSTRAP_EMAIL = 'admin@example.com'
$secure = Read-Host 'Enter a new admin password (16+ characters)' -AsSecureString
$env:DIGICART_ADMIN_BOOTSTRAP_PASSWORD = [System.Net.NetworkCredential]::new('', $secure).Password
mvn -o spring-boot:run
```

Wait for the log line `DigiCart administrator bootstrap completed`. Stop the process with Ctrl+C, then clear the bootstrap values before normal use:

```powershell
Remove-Item Env:DIGICART_ADMIN_BOOTSTRAP_ENABLED, Env:DIGICART_ADMIN_BOOTSTRAP_FIRST_NAME, Env:DIGICART_ADMIN_BOOTSTRAP_LAST_NAME, Env:DIGICART_ADMIN_BOOTSTRAP_EMAIL, Env:DIGICART_ADMIN_BOOTSTRAP_PASSWORD -ErrorAction SilentlyContinue
```

Use an 8–72 character password with uppercase, lowercase, numeric and special characters. The runner refuses incomplete input, refuses to promote an existing customer, and skips when an enabled administrator already exists. Keep the password in the user's password manager. This provisioning runner is disabled by default; never leave the enable flag or password in persistent machine-wide environment variables. Password rotation is done through the approved operator process; never edit role values through customer management.

## Dashboard

The protected workspace includes:

- **Overview:** active catalog and customer counts, plus report summaries.
- **Products:** list products, create a product, configure product options, set stock and optional variant price/image/description overrides, mark options unavailable, and soft-deactivate products. Deactivation removes matching open cart lines and preserves completed orders.
- **Customers:** find customers by ID or select a recent account, update name/email/enabled state, and view safe account data. Password hashes, tokens, and role changes are never exposed. The last enabled administrator cannot be disabled.
- **Business reports:** daily, monthly, yearly and overall totals. Only successful orders count. Revenue uses the paid order total, category lines use historical checkout snapshots, and date boundaries use `Asia/Kolkata` while stored timestamps remain UTC.

## Product options

For footwear, product creation suggests **Size: UK 6–UK 11** and **Colour**. Admins can edit these dimensions or add/remove dimensions and comma-separated values before generating option combinations. For watches, creation suggests dial colour, strap colour and strap material; all dimensions remain editable, so admins can configure case size, movement or other product-specific options. Each generated combination receives its own stock and may override price, image URL and description. Subsequent option management updates inventory, overrides and active/available status. Option values are saved as immutable product variant combinations; create another product when the option dimension/value set itself must be changed after creation.

When a customer selects a combination, the product page updates the option label, price, description, image and stock. The variant ID and selected options travel through cart, checkout inventory reservation, and immutable order snapshots. The backend verifies availability and price; client-submitted prices are never trusted.

## Main API routes

All `/admin/**` routes require a valid ADMIN cookie and CSRF token for writes.

| Method | Route | Purpose |
|---|---|---|
| `GET` | `/admin/products` | Paged catalog with product options |
| `POST` | `/admin/products/add` | Add a product and its option combinations |
| `PUT` | `/admin/products/{productId}/variants/{variantId}` | Change option stock, overrides or availability |
| `DELETE` | `/admin/products/delete/{productId}` | Soft-deactivate a product |
| `GET` | `/admin/users` | Paged customer/account list |
| `GET` | `/admin/user/getbyid/{userId}` | Account detail |
| `PUT` | `/admin/user/modify/{userId}` | Update safe profile/enabled fields |
| `GET` | `/admin/business/daily?date=YYYY-MM-DD` | Daily report (date defaults to today in India) |
| `GET` | `/admin/business/monthly?year=YYYY&month=MM` | Monthly report |
| `GET` | `/admin/business/yearly?year=YYYY` | Yearly report |
| `GET` | `/admin/business/overall` | Overall report |

Audit events record administrator product and customer changes without storing secrets.
