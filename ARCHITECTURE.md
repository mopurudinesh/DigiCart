# ARCHITECTURE.md

# DigiCart — Master Product Requirements & Technical Architecture

**Project:** DigiCart E-Commerce Application  
**Document Type:** Master PRD, Technical Architecture, and AI Coding Agent Instructions  
**Version:** 1.0  
**Status:** Approved requirements; implementation status to be determined by repository inspection  
**Environment:** Local Windows Development  
**Primary Currency:** INR (₹)  
**Deployment:** Out of Scope

---

# 1. Instructions to My AI Coding Agent

You are my **Senior Full-Stack Engineer, Software Architect, Database Engineer, Security Engineer, and QA Engineer** responsible for building DigiCart.

I want a complete, maintainable, secure, production-quality e-commerce application.

Treat this document as the primary source of truth for the project.

Your responsibilities include:

1. Inspect my existing project and local development environment.
2. Understand the current implementation before changing anything.
3. Design the application architecture and database carefully.
4. Implement features in the phases specified below.
5. Write clean, readable, maintainable code.
6. Follow my exact technology requirements.
7. Protect existing files, databases, credentials, and user data.
8. Implement both frontend and backend validation.
9. Write automated tests.
10. Verify every module before proceeding.
11. Keep project documentation synchronized with the implementation.
12. Explain significant architectural decisions and trade-offs.
13. Ask for approval before performing restricted or destructive operations.

Do not treat this as a quick prototype.

Build the application with the engineering quality expected of a real commercial product, while keeping the architecture practical for local development.

## 1.1 Mandatory Execution Rules

- Never assume an existing feature works without verifying it.
- Never overwrite working code without inspecting its dependencies.
- Never remove functionality merely to simplify implementation.
- Never introduce unrelated frameworks or libraries.
- Never expose credentials or secrets.
- Never hard-code database passwords, JWT secrets, or payment secrets.
- Never use floating-point arithmetic for money.
- Never trust prices, totals, roles, or user IDs supplied by the frontend.
- Never return JPA entities directly from public APIs.
- Never implement authorization exclusively in the frontend.
- Never perform destructive database operations without my explicit approval.
- Never mark a phase complete without verification evidence.
- Never deploy the application.
- Never introduce Docker unless I explicitly approve it.
- Never claim that a test passed unless you actually executed it.

If a requirement is unclear or conflicts with the existing implementation, explain the conflict and propose a safe solution.

## 1.2 Agent Working Method

For every implementation phase:

1. **Inspect:** Review relevant code, configuration, and dependencies.
2. **Plan:** Explain the files, database changes, and APIs involved.
3. **Approve:** Request permission for restricted operations.
4. **Implement:** Make small, coherent changes.
5. **Test:** Run appropriate automated and manual verification.
6. **Review:** Check security, maintainability, and regressions.
7. **Document:** Update architecture and progress documentation.
8. **Report:** Summarize completed work, changed files, tests, and remaining issues.

Do not implement the entire application in one uncontrolled operation.

Proceed phase by phase.

---

# 2. Product Vision

DigiCart is a full-stack e-commerce application that allows customers to discover products, manage shopping carts, complete secure online payments, and review purchase history.

Administrators can manage products, view and update permitted customer information, and analyze business performance.

The application must provide a consistent shopping experience across desktop, tablet, and mobile browsers.

## 2.1 Primary Objectives

- Secure customer registration and authentication.
- Role-based customer and administrator access.
- Product and category browsing.
- Reliable shopping cart functionality.
- Secure Razorpay payment integration.
- Accurate order creation and history.
- Administrative product and customer management.
- Business reporting.
- Correct financial calculations.
- Reliable database persistence.
- Maintainable frontend and backend architecture.
- Automated testing and reproducible local setup.

## 2.2 User Roles

### CUSTOMER

A customer can:

- Register an account.
- Log in and log out.
- View their account information.
- Browse categories and products.
- Add products to their cart.
- Change quantities.
- Remove products.
- Review cart totals.
- Complete test payments.
- View their successful orders.

A customer cannot:

- Access another customer's data.
- Change product prices or stock.
- Access administrator APIs.
- Create administrator accounts.
- Change payment status.
- Modify historical order prices.

### ADMIN

An administrator can:

- Log in through a dedicated administrator interface.
- Access the administrator dashboard.
- Add and manage products.
- Deactivate products.
- View permitted customer information.
- Update permitted customer details.
- View business reports.
- Log out.

Administrative operations must be protected on the backend.

Administrator accounts must never be created through public registration.

---

# 3. Scope and Delivery Strategy

## 3.1 Required Modules

| Module | Responsibility |
|---|---|
| Authentication | Registration, login, logout, sessions, authorization |
| Product Management | Categories, products, images, catalog |
| Cart Management | Cart items, quantities, totals |
| Payment | Razorpay checkout, verification, reconciliation |
| Order Management | Successful orders and purchase history |
| Admin Management | Products, users, business reporting |
| Shared Infrastructure | Validation, security, migrations, errors, logging, tests |

## 3.2 Required Customer Screens

- Registration
- Login
- Customer Home
- Cart
- Orders
- Access Denied
- Not Found

## 3.3 Required Admin Screens

- Admin Login
- Admin Dashboard
- Product Management Forms
- Customer Details Forms
- Customer Modification Forms
- Daily Business Report
- Monthly Business Report
- Yearly Business Report
- Overall Business Report

The admin forms and reports may use reusable Material UI dialogs.

## 3.4 Out of Scope

Do not implement these without approval:

- Production deployment.
- Docker or Kubernetes.
- Microservice orchestration.
- Redis.
- Elasticsearch.
- Message brokers.
- Native mobile applications.
- Live Razorpay transactions.
- Coupons or loyalty programs.
- Customer reviews (now explicitly approved by the user for product detail pages; authenticated customer submissions, public reading, one review per customer/product; purchase verification waits for order history).
- Product recommendations.
- Multi-vendor marketplaces.
- Returns and refunds.
- Shipment tracking.
- Email or SMS delivery integrations.
- Multi-currency checkout.

The architecture should permit future extensions without implementing them prematurely.

---

# 4. Technology Stack

Use the following technologies unless an existing repository constraint requires an approved change.

## 4.1 Frontend

| Component | Technology |
|---|---|
| Language | JavaScript |
| UI Framework | React |
| Build Tool | Vite |
| Component Library | Material UI |
| Routing | React Router |
| Styling | CSS and MUI Theme |
| HTTP Client | Fetch API or Axios |
| Forms | React forms with maintained validation |
| Phone Input | Maintained international phone input component |
| Phone Validation | Maintained phone validation library |
| Unit Testing | Vitest |
| Component Testing | React Testing Library |

Use `.jsx` for React components.

Use `.js` for regular JavaScript modules.

Initialize Vite using its JavaScript template when creating a new frontend.

Do not introduce:

- TypeScript.
- `.tsx` files.
- TypeScript interfaces.
- Type annotations.
- TypeScript configuration.
- Tailwind CSS without approval.

Use stable, compatible dependency versions and document the selected versions.

## 4.2 Backend

| Component | Technology |
|---|---|
| Language | Java |
| Framework | Spring Boot |
| Build Tool | Maven |
| Runtime | Java 17 minimum |
| HTTP | Spring Web |
| Authentication | Spring Security |
| Persistence | Spring Data JPA |
| ORM | Hibernate |
| Database | MySQL |
| Validation | Jakarta Bean Validation |
| Password Hashing | BCrypt |
| Token Authentication | Maintained JWT Library |
| Phone Validation | Google libphonenumber |
| Database Migration | Flyway |
| API Documentation | Springdoc OpenAPI |
| Unit Testing | JUnit |
| Integration Testing | Spring Boot Test |
| Controller Testing | MockMvc |

Prefer stable Spring Boot and dependency versions compatible with Java 17.

Do not upgrade Java or Spring Boot merely because a newer version exists.

## 4.3 Payment Gateway

Use:

- Razorpay Java SDK on the backend.
- Razorpay Checkout on the frontend.
- Razorpay Test Mode only.

The Razorpay Key Secret must remain exclusively on the backend.

## 4.4 Database

Use MySQL with:

- InnoDB.
- UTF8MB4 character encoding.
- Foreign keys.
- Unique constraints.
- Appropriate indexes.
- Transaction management.
- Flyway migrations.

Do not use `hibernate.hbm2ddl.auto=update` as the database migration strategy.

Use Flyway to manage schema changes.

---

# 5. Local Development Environment

This application runs locally on Windows.

| Component | Address |
|---|---|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| API Base URL | http://localhost:8080/api |
| MySQL Host | localhost |
| MySQL Port | 3306 |
| Proposed Database | digicart_db |

MySQL Server, MySQL Workbench, and related tools are already installed.

Do not reinstall them unnecessarily.

## 5.1 Environment Inspection

Before implementing anything, inspect:

- Repository structure.
- Existing frontend files.
- Existing backend files.
- Git status.
- Java installation.
- Maven availability.
- Node.js installation.
- npm installation.
- MySQL service status.
- MySQL connectivity.
- Existing database names.
- Existing environment configuration.
- Existing migration files.
- Existing tests.
- Existing application ports.

Use PowerShell-compatible commands.

Examples:

```powershell
java -version
mvn -version
node --version
npm --version
git status
Get-Service *mysql*
Test-NetConnection localhost -Port 3306
Test-NetConnection localhost -Port 8080
Test-NetConnection localhost -Port 5173
```

These commands provide preliminary diagnostics.

They do not prove that a running service is healthy.

Verify application readiness through actual health checks or API requests.

Do not assume MySQL credentials.

Do not print passwords or secrets.

## 5.2 Database Approval Policy

The proposed database name is:

`digicart_db`

Before creating or changing anything:

1. Inspect the existing MySQL server.
2. Determine whether the proposed database already exists.
3. Identify relevant existing tables.
4. Review existing Flyway migrations.
5. Report findings.
6. Propose the required changes.
7. Ask for my approval.

My approval is mandatory before:

- Creating a database.
- Creating a database user.
- Granting privileges.
- Changing database permissions.
- Dropping tables.
- Modifying existing data.
- Running migrations that alter an existing database.
- Deleting records.
- Resetting or replacing schemas.

Never delete existing data without explicit approval.

## 5.3 Database Credentials

Use a dedicated application database account.

Apply least-privilege permissions.

Keep credentials outside Git.

Use environment variables or ignored local configuration.

Provide an `.env.example` or equivalent configuration template containing placeholders only.

Never store my MySQL root password in project files.

---

# 6. Architectural Strategy

The original learning material describes separate services for authentication, products, cart, payment, orders, and administration.

For this implementation, use a **modular monolith** by default.

Each business module must have clear internal boundaries.

This provides the separation of responsibilities associated with service-oriented architecture without introducing unnecessary infrastructure.

Do not create independently deployed microservices unless I approve that change.

## 6.1 Backend Modules

Use a root package such as:

`com.digicart`

Recommended structure:

```text
backend/
  pom.xml
  src/
    main/
      java/com/digicart/
        DigiCartApplication.java
        config/
        security/
        common/
          exception/
          response/
          validation/
          util/
        auth/
          controller/
          dto/
          service/
          repository/
          entity/
        product/
          controller/
          dto/
          service/
          repository/
          entity/
        cart/
          controller/
          dto/
          service/
          repository/
          entity/
        payment/
          controller/
          dto/
          service/
          repository/
        order/
          controller/
          dto/
          service/
          repository/
          entity/
        admin/
          controller/
          dto/
          service/
        recovery/
    main/resources/
      application.yml
      db/migration/
    test/
      java/com/digicart/
```

Use existing package conventions if the repository already contains a reasonable architecture.

Avoid unnecessary restructuring.

## 6.2 Layer Responsibilities

### Controller

Controllers must:

- Define HTTP endpoints.
- Accept request DTOs.
- Apply validation.
- Obtain authenticated user context.
- Call services.
- Return response DTOs and HTTP status codes.

Controllers must not contain complex business logic.

### Service

Services must:

- Enforce business rules.
- Coordinate repositories.
- Manage transactions.
- Enforce ownership constraints.
- Calculate monetary values.
- Handle payment workflows.
- Map business results into DTOs.

### Repository

Repositories must:

- Perform database operations.
- Provide efficient queries.
- Support pagination and filtering.
- Use database-level constraints where necessary.

### Entity

Entities must:

- Represent persisted data.
- Define relationships.
- Maintain persistence constraints.
- Avoid unnecessary exposure through APIs.

### DTO

DTOs must:

- Define request and response contracts.
- Prevent sensitive information exposure.
- Avoid circular serialization.
- Keep API contracts independent of JPA entities.

### Security

Security components must:

- Validate authentication.
- Enforce roles.
- Protect endpoints.
- Handle token revocation.
- Configure CORS and CSRF defenses.

### Exception Handling

Use centralized exception handling.

Do not return raw stack traces or SQL errors to clients.

---

# 7. Frontend Architecture

Recommended structure:

```text
frontend/
  package.json
  vite.config.js
  index.html
  src/
    main.jsx
    App.jsx
    app/
      router.jsx
      theme.js
    api/
      client.js
      authApi.js
      productApi.js
      cartApi.js
      paymentApi.js
      orderApi.js
      adminApi.js
    components/
      layout/
        Header.jsx
        Footer.jsx
        Logo.jsx
      navigation/
        ProfileDropdown.jsx
        CartIcon.jsx
      products/
        ProductCard.jsx
        CategoryNavigation.jsx
      cart/
        CartItem.jsx
        OrderSummary.jsx
      common/
        LoadingState.jsx
        ErrorState.jsx
        EmptyState.jsx
        ConfirmDialog.jsx
    context/
      AuthContext.jsx
      CartContext.jsx
    hooks/
    pages/
      auth/
        LoginPage.jsx
        RegisterPage.jsx
        AdminLoginPage.jsx
      customer/
        CustomerHomePage.jsx
        CartPage.jsx
        OrdersPage.jsx
      admin/
        AdminDashboardPage.jsx
      NotFoundPage.jsx
      AccessDeniedPage.jsx
    utils/
      currency.js
      validation.js
    styles/
    test/
```

Adapt this structure to the existing repository when necessary.

## 7.1 Frontend Rules

- Keep components small and reusable.
- Use functional React components.
- Use React hooks correctly.
- Do not duplicate API request logic.
- Centralize authentication state.
- Centralize cart count updates.
- Use shared loading and error states.
- Avoid direct DOM manipulation.
- Do not store JWTs in localStorage.
- Do not store JWTs in sessionStorage.
- Do not expose payment secrets.
- Do not trust frontend authorization checks as a security boundary.

## 7.2 API Client

Use a centralized API client.

Base URL:

`http://localhost:8080/api`

Every authenticated browser request must include credentials.

For Fetch:

```javascript
credentials: "include"
```

For Axios:

```javascript
withCredentials: true
```

Handle common responses centrally:

| Status | Behavior |
|---|---|
| 200 | Success |
| 201 | Created |
| 204 | Success without response body |
| 400 | Validation or malformed request |
| 401 | Authentication required |
| 403 | Access denied |
| 404 | Resource not found |
| 409 | Business conflict |
| 422 | Semantically invalid operation, where appropriate |
| 429 | Rate limit exceeded |
| 500 | Unexpected server error |
| 503 | Temporary service unavailable |

Protected pages must redirect unauthenticated customers to Login.

Do not automatically redirect on every 403; show Access Denied when appropriate.

---

# 8. UI/UX Design Requirements

Use Material UI and a centralized theme.

The interface must be:

- Modern.
- Clean.
- Consistent.
- Responsive.
- Accessible.
- Easy to navigate.
- Appropriate for a commercial storefront.

## 8.1 Design System

Create shared theme tokens for:

- Primary color.
- Secondary color.
- Background colors.
- Text colors.
- Typography.
- Spacing.
- Border radius.
- Shadows.
- Button styles.
- Form styles.
- Cards.
- Dialogs.
- Tables.

Use a consistent design across customer and administrator interfaces.

## 8.2 Responsive Design

Support:

- Mobile phones.
- Tablets.
- Desktop browsers.

Use responsive grids and MUI breakpoints.

Prevent horizontal overflow.

Ensure forms and dialogs remain usable on small screens.

## 8.3 Accessibility

Implement:

- Semantic HTML.
- Proper input labels.
- Keyboard navigation.
- Visible focus states.
- Accessible dialogs.
- Descriptive button names.
- Meaningful error messages.
- Sufficient color contrast.
- Alternative text for product images.

## 8.4 Standard Page States

Every data-driven page must support:

1. Initial loading.
2. Successful data loading.
3. Empty results.
4. Recoverable error.
5. Authentication expiration.
6. Network failure.

Do not display a blank screen when an API fails.

## 8.5 Currency Formatting

All customer-facing monetary values must use INR.

Example:

`₹1,299.00`

Use a centralized formatter based on `Intl.NumberFormat`.

The backend remains authoritative for monetary values.

---

# 9. Database Design

The database must preserve relational integrity and historical purchase information.

## 9.1 Required Core Tables

1. `users`
2. `jwt_tokens`
3. `categories`
4. `products`
5. `product_images`
6. `cart_items`
7. `orders`
8. `order_items`

Additional support tables may be introduced when justified by payment reliability, auditability, or recovery requirements.

## 9.2 Users

Table: `users`

| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key |
| username | VARCHAR(50) | Required, unique |
| email | VARCHAR(254) | Required, unique |
| password_hash | VARCHAR(255) | Required |
| phone_number | VARCHAR(20) | Nullable, E.164 format |
| role | VARCHAR(20) | CUSTOMER or ADMIN |
| enabled | BOOLEAN | Default true |
| created_at | DATETIME(6) | Required |
| updated_at | DATETIME(6) | Required |

Requirements:

- Normalize email consistently.
- Enforce uniqueness at the database level.
- Hash passwords using BCrypt.
- Never store plaintext passwords.
- Never expose password hashes.
- Public registration always creates CUSTOMER accounts.
- Use server-controlled timestamps.

## 9.3 JWT Tokens

Table: `jwt_tokens`

| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key |
| user_id | BIGINT | Foreign key |
| token_hash | VARCHAR(128) | Unique |
| jwt_id | VARCHAR(100) | Unique |
| expires_at | DATETIME(6) | Required |
| revoked_at | DATETIME(6) | Nullable |
| created_at | DATETIME(6) | Required |

Store a token hash or identifier rather than the raw JWT.

Requirements:

- Associate each token with its user.
- Reject expired tokens.
- Reject revoked tokens.
- Support logout invalidation.
- Index token lookup fields.
- Periodically clean up expired records using a safe maintenance mechanism.

## 9.4 Categories

Table: `categories`

| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key |
| name | VARCHAR(100) | Required, unique |
| description | TEXT | Optional |
| active | BOOLEAN | Default true |
| created_at | DATETIME(6) | Required |
| updated_at | DATETIME(6) | Required |

One category has many products.

## 9.5 Products

Table: `products`

| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key |
| category_id | BIGINT | Foreign key |
| name | VARCHAR(200) | Required |
| description | TEXT | Required |
| price | DECIMAL(19,2) | Greater than zero |
| stock | INT | Zero or greater |
| active | BOOLEAN | Default true |
| version | BIGINT | Optimistic locking support |
| created_at | DATETIME(6) | Required |
| updated_at | DATETIME(6) | Required |

Requirements:

- Use `BigDecimal` for prices.
- Reject negative stock.
- Reject zero or negative prices.
- Prevent inactive products from being purchased.
- Preserve products referenced by historical orders.
- Apply a concurrency strategy to stock updates.

## 9.6 Product Images

Table: `product_images`

| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key |
| product_id | BIGINT | Foreign key |
| image_url | VARCHAR(2048) | Required |
| display_order | INT | Default zero |
| alt_text | VARCHAR(255) | Optional |

A product can have multiple images.

Display the first image according to `display_order`.

Use a placeholder when an image is unavailable.

Validate image URLs and allow only approved schemes and sources.

## 9.7 Cart Items

Table: `cart_items`

| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key |
| user_id | BIGINT | Foreign key |
| product_id | BIGINT | Foreign key |
| quantity | INT | Greater than zero |
| created_at | DATETIME(6) | Required |
| updated_at | DATETIME(6) | Required |

Create a unique constraint on:

`(user_id, product_id)`

This prevents duplicate cart rows.

One user may have many cart items.

## 9.8 Orders

Table: `orders`

| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key |
| user_id | BIGINT | Foreign key |
| status | VARCHAR(30) | Required |
| subtotal_amount | DECIMAL(19,2) | Required |
| shipping_amount | DECIMAL(19,2) | Required |
| total_amount | DECIMAL(19,2) | Required |
| currency | CHAR(3) | INR |
| razorpay_order_id | VARCHAR(100) | Unique when present |
| razorpay_payment_id | VARCHAR(100) | Unique when present |
| created_at | DATETIME(6) | Required |
| paid_at | DATETIME(6) | Nullable |
| updated_at | DATETIME(6) | Required |

Minimum supported statuses:

- PENDING
- SUCCESS
- FAILED

If necessary, introduce additional internal statuses such as payment verification pending, expired, or cancelled.

Document permitted state transitions.

Never downgrade a successful order because of a late or duplicate payment callback.

## 9.9 Order Items

Table: `order_items`

| Column | Type | Rules |
|---|---|---|
| id | BIGINT | Primary key |
| order_id | BIGINT | Foreign key |
| product_id | BIGINT | Nullable reference if justified |
| product_name | VARCHAR(200) | Purchase snapshot |
| product_description | TEXT | Purchase snapshot |
| product_image_url | VARCHAR(2048) | Purchase snapshot |
| category_name | VARCHAR(100) | Purchase snapshot |
| quantity | INT | Greater than zero |
| unit_price | DECIMAL(19,2) | Purchase price |
| line_total | DECIMAL(19,2) | Required |

Historical order details must remain accurate even after:

- Product price changes.
- Product name changes.
- Product description changes.
- Product image changes.
- Product deactivation.
- Category changes.

Order items are immutable purchase snapshots.

Never calculate historical order totals using current product prices.

## 9.10 Payment Support Data

For payment reliability, introduce a `payment_attempts` table if the existing schema does not already provide equivalent functionality.

Suggested fields:

- id
- order_id
- provider
- provider_order_id
- provider_payment_id
- status
- amount
- currency
- idempotency_key
- created_at
- updated_at

Use unique constraints for provider identifiers and idempotency keys where applicable.

Never store card numbers, CVVs, or sensitive payment credentials.

## 9.11 Database Relationships

```text
users
 ├── jwt_tokens
 ├── cart_items
 │    └── products
 └── orders
      ├── payment_attempts
      └── order_items
           └── products (optional historical reference)

categories
 └── products
      └── product_images
```

## 9.12 Database Indexes

Create indexes for:

- User email.
- Username.
- Token hash or JWT ID.
- Token expiry.
- Product category.
- Product active status.
- Cart user ID.
- Cart user/product uniqueness.
- Orders by user, status, and creation date.
- Order items by order ID.
- Razorpay order ID.
- Razorpay payment ID.

Avoid unnecessary indexes.

Use query plans to validate performance when needed.

## 9.13 Database Migration Rules

Use Flyway migration files:

```text
V1__create_users.sql
V2__create_jwt_tokens.sql
V3__create_catalog.sql
V4__create_cart.sql
V5__create_orders.sql
V6__create_payment_attempts.sql
```

These filenames are illustrative. Preserve existing migration history if present.

Rules:

- Never rewrite an applied migration.
- Add a new migration for subsequent schema changes.
- Review SQL before execution.
- Obtain approval before modifying an existing database.
- Never use automatic schema recreation.
- Keep schema changes version-controlled.
- Verify constraints and indexes after migration.

---

# 10. Authentication Service

## 10.1 Registration

Endpoint:

`POST /api/users/register`

Required fields:

- username
- email
- password

Optional field:

- phoneNumber

Validation:

- Username: 3–50 characters.
- Email: valid format and unique.
- Password: minimum 12 characters for new accounts.
- Phone: validate using libphonenumber if supplied.
- Reject empty or malformed input.
- Reject duplicate usernames and emails.

The backend must always assign:

`CUSTOMER`

Never accept an administrator role from public registration.

Success:

`201 Created`

Duplicate account:

`409 Conflict`

Invalid input:

`400 Bad Request`

Never return the password.

## 10.2 Login

Endpoint:

`POST /api/auth/login`

Request:

```json
{
  "username": "customer1",
  "password": "example-password"
}
```

The username field may accept a username or email if implemented consistently.

Login requirements:

1. Find the user.
2. Check account status.
3. Verify BCrypt password.
4. Generate signed JWT.
5. Save token identifier or hash.
6. Set authentication cookie.
7. Return safe user information.

JWT cookie:

`authToken`

Requirements:

- HttpOnly.
- Secure in HTTPS environments.
- Appropriate SameSite policy.
- One-hour access-token expiry.
- Explicit path and expiry settings.
- No JWT in localStorage.

For local HTTP development, use an explicitly documented development cookie configuration.

Do not weaken production cookie settings globally.

Return:

```json
{
  "username": "customer1",
  "role": "CUSTOMER"
}
```

Use the same generic error message for an invalid username and invalid password.

## 10.3 Current User

Endpoint:

`GET /api/users/me`

Return:

- id
- username
- email
- role

Do not return sensitive credentials.

## 10.4 Logout

Endpoint:

`POST /api/auth/logout`

Requirements:

- Revoke the active token.
- Clear the cookie.
- Invalidate the current session.
- Return a successful response.
- Ensure the revoked token no longer works.

## 10.5 Security Requirements

Use Spring Security.

The authentication filter must:

- Read the JWT from the cookie.
- Validate the signature.
- Validate expiry.
- Validate token revocation status.
- Resolve the authenticated user.
- Populate Spring Security's authentication context.

Never trust a user ID supplied in a request body to determine ownership.

## 10.6 CSRF Protection

Because authentication uses cookies, implement CSRF protection for state-changing requests.

Use a suitable CSRF token strategy compatible with React and Spring Security.

Do not disable CSRF protection merely to make requests work.

Configure CORS to allow:

`http://localhost:5173`

when using credentialed requests.

Never combine wildcard origins with credentialed CORS.

## 10.7 Rate Limiting

Apply reasonable protection to:

- Login.
- Registration.
- Authentication recovery.
- Sensitive administrative operations.

Do not expose whether an email address belongs to an account through recovery responses.

## 10.8 Account Recovery

Implement recovery functionality only through a secure, approved delivery mechanism.

If email or SMS integration is not configured:

- Do not invent a working recovery flow.
- Do not expose reset tokens in public responses.
- Document the dependency.
- Keep recovery functionality disabled until an approved delivery mechanism is available.

---

# 11. Product Management Service

## 11.1 Categories API

Endpoint:

`GET /api/categories`

Authentication required.

Return active categories in a stable order.

## 11.2 Products API

Endpoint:

`GET /api/products`

Supported parameters:

- category
- page
- size
- sort

The original product requirement supports category filtering.

Add pagination to avoid unbounded catalog responses.

Example:

`GET /api/products?category=Electronics&page=0&size=12`

Product response fields:

- id
- name
- description
- price
- categoryName
- imageUrls
- stockAvailable

Do not expose internal entity relationships.

## 11.3 Product Browsing

The customer home page must contain:

- Store logo.
- Cart icon.
- Cart count badge.
- Profile dropdown.
- Category navigation.
- Product grid.
- Footer.

On initial load:

- Fetch categories.
- Select the first category.
- Load its products.

When the customer changes categories:

- Update the selected category.
- Fetch the corresponding products.
- Show loading state.
- Show an empty state if necessary.

## 11.4 Product Cards

Each card must show:

- Product image.
- Product name.
- Short description.
- Price.
- Stock availability.
- Add to Cart button.

Disable Add to Cart for unavailable products.

Backend validation remains mandatory.

## 11.5 Sample Catalog

Do not invent the final store identity or product catalog.

Before seeding sample products, ask me to confirm:

- Store name.
- Product categories.
- Sample product names.
- Product prices.
- Initial stock.
- Image sources.

Seed sample data only with approval.

Use an explicit development seed mechanism.

Do not silently insert sample records every time the application starts.

---

# 12. Cart Management Service

## 12.1 Required APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/cart/add | Add product |
| GET | /api/cart | View cart |
| PUT | /api/cart/update | Change quantity |
| DELETE | /api/cart/remove | Remove product |
| GET | /api/cart/count | Cart quantity count |

All endpoints require authentication.

## 12.2 Add to Cart

Request:

```json
{
  "productId": 101
}
```

Requirements:

- Obtain user from authentication context.
- Verify product exists.
- Verify product is active.
- Verify stock availability.
- Add quantity one.
- Increment existing cart quantity.
- Prevent duplicate cart rows.
- Handle concurrent add requests safely.

Do not accept the user ID from the frontend.

## 12.3 Cart Count

The cart badge must display the sum of quantities.

Example:

- Product A: quantity 2.
- Product B: quantity 3.

Badge count:

`5`

Refresh the badge after every cart mutation.

## 12.4 View Cart

Return:

- Product ID.
- Product name.
- Product image.
- Unit price.
- Quantity.
- Line total.
- Subtotal.
- Shipping.
- Platform fee.
- GST.
- Total product quantity.
- Grand total.

Calculate prices on the backend.

## 12.5 Shipping Policy

Current customer charges (updated by the user on 2026-11-28):

- No delivery charge.
- Platform fee of ₹5 for a non-empty cart.
- GST at 0.8% on the product subtotal only; exclude the platform fee from the taxable amount.
- An empty cart has no platform fee or GST.

Calculate all charges and totals on the backend using decimal arithmetic. The product subtotal alone forms the GST base; round GST to two decimal places using half-up rounding.

Centralize the shipping policy.

Do not duplicate shipping calculations across controllers, frontend components, and payment logic.

## 12.6 Quantity Changes

Endpoint:

`PUT /api/cart/update`

Request:

```json
{
  "productId": 101,
  "quantity": 3
}
```

Rules:

- Quantity must not exceed available stock.
- Quantity cannot be negative.
- Quantity zero removes the item.
- Only the authenticated user's cart may be modified.

## 12.7 Remove Product

Endpoint:

`DELETE /api/cart/remove`

Use a validated product ID.

Remove only the matching item belonging to the authenticated user.

## 12.8 Cart Page

Route:

`/cart`

Display:

- Shared Header.
- Cart item rows.
- Product images.
- Product names.
- Unit prices.
- Quantity controls.
- Line totals.
- Remove buttons.
- Order Summary.
- Proceed to Checkout button.
- Shared Footer.

Empty state:

"Your cart is empty. Start shopping!"

Include a link to:

`/customerhome`

## 12.9 Cart Concurrency

Cart contents do not reserve stock.

Revalidate stock during checkout.

Do not assume that stock available when an item was added will remain available during payment.

---

# 13. Payment Service

Payment processing is a security-critical module.

Use Razorpay Test Mode.

## 13.1 Environment Variables

Backend configuration must read:

```text
RAZORPAY_KEY_ID
RAZORPAY_KEY_SECRET
```

Never commit actual values.

The public Key ID may be returned to the frontend.

The Key Secret must never be returned.

## 13.2 Payment Creation

Endpoint:

`POST /api/payment/create`

Requirements:

1. Authenticate the customer.
2. Verify the cart is not empty.
3. Validate all products.
4. Validate stock.
5. Calculate totals on the backend.
6. Convert INR to paise exactly.
7. Create an immutable checkout snapshot.
8. Create a Razorpay order.
9. Persist a local pending order.
10. Return checkout configuration.

Example response:

```json
{
  "orderId": 501,
  "razorpayOrderId": "order_example",
  "amount": 129900,
  "currency": "INR",
  "keyId": "rzp_test_example"
}
```

The example values are illustrative.

Use `BigDecimal` and exact integer conversion for paise.

Do not multiply floating-point values by 100.

## 13.3 Payment Creation Reliability

A payment gateway call is an external network operation.

Do not assume it participates in a MySQL transaction.

Design for partial failures.

Requirements:

- Use idempotency for repeated checkout requests.
- Avoid duplicate local orders.
- Record provider identifiers.
- Handle gateway timeouts.
- Handle cases where Razorpay created an order but the local update failed.
- Use a recoverable payment state.
- Never retry payment creation blindly.

A disabled checkout button is helpful UX but is not sufficient idempotency protection.

## 13.4 Razorpay Checkout

The frontend must:

1. Call the payment creation API.
2. Load Razorpay Checkout.
3. Open the checkout interface.
4. Display the backend-calculated amount.
5. Handle payment success.
6. Handle payment failure.
7. Handle user cancellation.
8. Prevent repeated submission while processing.

Use the public Key ID returned by the backend.

Never call Razorpay's authenticated Orders API directly from React.

## 13.5 Payment Verification

Endpoint:

`POST /api/payment/verify`

Request:

```json
{
  "razorpay_order_id": "order_example",
  "razorpay_payment_id": "pay_example",
  "razorpay_signature": "signature_example"
}
```

Requirements:

- Authenticate the customer.
- Find the matching local order.
- Verify ownership.
- Compare the supplied Razorpay order ID with the stored ID.
- Verify the signature on the backend.
- Validate payment identity, amount, currency, and final payment state through trusted gateway information.
- Ensure the payment belongs to the correct order.
- Prevent replay and duplicate fulfillment.

Do not mark an order SUCCESS merely because the frontend reports success.

## 13.6 Payment State Transitions

Supported conceptual flow:

```text
PENDING
   |
   +--> SUCCESS
   |
   +--> FAILED
```

Additional internal states may be required for verification and recovery.

A failed or malformed verification request must not automatically overwrite a payment that has already succeeded.

Distinguish:

- Invalid verification request.
- Actual failed payment.
- Cancelled checkout.
- Gateway timeout.
- Payment awaiting confirmation.

## 13.7 Checkout Snapshot

Freeze purchased product details and prices when creating the local checkout order.

Do not recalculate the purchase price from mutable product records after payment.

Order item snapshots must preserve:

- Product name.
- Description.
- Image.
- Category.
- Quantity.
- Unit price.
- Line total.

## 13.8 Inventory Management

Prevent overselling.

Use an explicit stock reservation or atomic stock deduction strategy.

The implementation must account for:

- Concurrent customers.
- Failed payments.
- Cancelled checkouts.
- Expired payment attempts.
- Duplicate verification.
- Payment recovery.

Document when inventory is reserved, deducted, released, or restored.

Do not decrement inventory twice for one payment.

## 13.9 Successful Payment

After trusted payment verification:

- Mark the order SUCCESS.
- Save payment identifiers.
- Record the payment timestamp.
- Finalize inventory exactly once.
- Ensure order item snapshots exist.
- Remove only purchased cart items.
- Preserve unrelated cart changes.
- Return a successful verification response.

The database changes required to finalize an order must be transactional.

## 13.10 Failed or Cancelled Payment

Requirements:

- Do not mark the order SUCCESS.
- Do not clear the cart.
- Do not permanently consume inventory.
- Display an appropriate message.
- Permit a safe retry where appropriate.

## 13.11 Payment Reconciliation

Implement a recovery mechanism for payments that succeeded at Razorpay but were not finalized locally.

Use a trusted provider status check and/or verified webhook processing.

Webhook requirements, if enabled:

- Verify provider signatures.
- Deduplicate events.
- Handle out-of-order delivery.
- Avoid duplicate order fulfillment.
- Never trust unsigned webhook payloads.

Do not expose local development services publicly without approval.

If webhooks cannot be tested locally, document the limitation and implement a safe server-side reconciliation path.

## 13.12 Payment Testing

Test:

- Successful payment.
- Failed payment.
- Cancelled checkout.
- Invalid signature.
- Duplicate verification.
- Concurrent verification.
- Gateway timeout.
- Network interruption.
- Stock conflict.
- Duplicate checkout submission.
- Payment success followed by browser closure.
- Reconciliation after an interrupted verification.

Use Razorpay's currently documented test payment methods.

Do not use real money.

---

# 14. Order Management Service

## 14.1 Orders API

Endpoint:

`GET /api/orders`

Authentication required.

Return only the logged-in customer's orders with status:

`SUCCESS`

Sort newest first.

Use a deterministic secondary sort by order ID.

Support pagination.

## 14.2 Order Response

Example:

```json
{
  "username": "customer1",
  "orders": [
    {
      "id": 501,
      "date": "2026-11-28T10:30:00Z",
      "subtotalAmount": 1200.00,
      "shippingAmount": 0.00,
      "totalAmount": 1200.00,
      "currency": "INR",
      "items": [
        {
          "productName": "Sample Product",
          "description": "Product description",
          "imageUrl": "/images/sample.jpg",
          "quantity": 2,
          "unitPrice": 600.00,
          "lineTotal": 1200.00
        }
      ]
    }
  ]
}
```

Use documented pagination metadata when returning paged results.

## 14.3 Order Data Rules

- User identity comes from authentication.
- Return only that user's orders.
- Return only SUCCESS orders.
- Use order item snapshots.
- Never use current product prices for historical orders.
- Never expose internal entities.
- Avoid N+1 queries.
- Use efficient fetching or DTO projections.
- Return an empty list when no orders exist.

## 14.4 Order Detail API

Optional endpoint:

`GET /api/orders/{orderId}`

The authenticated customer must own the requested order.

Unauthorized access to another customer's order must not disclose order information.

## 14.5 Orders Page

Route:

`/orders`

Display:

- Shared Header.
- Shared Footer.
- Order ID.
- Order date.
- Order total.
- Purchased products.
- Product images.
- Product names.
- Product descriptions.
- Quantities.
- Unit prices.
- Line totals.

Use ₹ and two decimal places.

## 14.6 Empty State

Display:

"You have not placed any orders yet"

Provide:

"Start Shopping"

Navigate to:

`/customerhome`

## 14.7 Navigation

The profile dropdown must include:

- Orders.
- Logout.

Clicking Orders opens:

`/orders`

Clicking the store logo opens:

`/customerhome`

After verified payment success, navigate to:

`/orders`

Do not navigate before the backend confirms successful verification.

---

# 15. Admin Service

## 15.1 Admin Login

Route:

`/admin/login`

Use the existing authentication system.

After successful ADMIN login, navigate to:

`/admin/dashboard`

If a CUSTOMER attempts admin login, show Access Denied.

Do not grant administrator privileges through the frontend.

## 15.2 Admin Account Provisioning

Do not create an administrator with hard-coded credentials.

Do not silently create a default administrator on every application startup.

Use an explicitly approved bootstrap process.

Require secure password configuration.

Document how administrator credentials are created and rotated.

## 15.3 Admin Dashboard

Route:

`/admin/dashboard`

Display the following actions:

1. Add Product.
2. Delete Product.
3. View User Details.
4. Modify User.
5. Daily Business.
6. Monthly Business.
7. Yearly Business.
8. Overall Business.

Use reusable MUI dialogs for forms and reports.

## 15.4 Admin API Convention

Keep administrator APIs under:

`/admin`

This preserves the learning material's routing convention.

Document that the frontend's ordinary customer API base path is `/api`, while admin endpoints use `/admin`.

Configure the API client accordingly.

## 15.5 Add Product

Endpoint:

`POST /admin/products/add`

Fields:

- name
- description
- price
- stock
- categoryId
- imageUrls

Validation:

- Name required.
- Description required.
- Price greater than zero.
- Stock zero or greater.
- Category must exist.
- Image URLs must be valid.
- Only ADMIN may execute.

## 15.6 Delete Product

Endpoint:

`DELETE /admin/products/delete/{productId}`

Use soft deletion by setting the product inactive.

Requirements:

- Confirm deletion in the frontend.
- Hide inactive products from the catalog.
- Prevent new cart additions.
- Remove or invalidate affected cart items safely.
- Preserve historical orders.
- Never cascade-delete order items.

## 15.7 View User

Endpoint:

`GET /admin/user/getbyid/{userId}`

Return:

- ID.
- Username.
- Email.
- Role.
- Account status.
- Created date.

Never return password hashes or tokens.

## 15.8 Modify User

Endpoint:

`PUT /admin/user/modify/{userId}`

Permitted fields:

- username
- email
- enabled status

Role modification is a sensitive administrative operation.

Do not enable arbitrary role promotion or demotion without an explicitly approved privilege-management policy.

Prevent accidental removal of the last administrator.

Validate uniqueness and record changes.

## 15.9 Business Reports

Required reports:

- Daily.
- Monthly.
- Yearly.
- Overall.

All reports must count only SUCCESS orders.

### Daily Report

`GET /admin/business/daily?date=YYYY-MM-DD`

### Monthly Report

`GET /admin/business/monthly?year=2026&month=11`

### Yearly Report

`GET /admin/business/yearly?year=2026`

### Overall Report

`GET /admin/business/overall`

## 15.10 Report Metrics

Return:

- Total revenue.
- Successful order count.
- Total quantity sold.
- Category-wise quantities sold.
- Category-wise revenue.

Calculate aggregates in the database.

Do not load every order into Java memory to compute reports.

Use historical order item category snapshots for category attribution.

## 15.11 Revenue Definition

For the initial release:

**Gross order revenue** is the sum of total amounts from SUCCESS orders, including charged shipping.

If product-only revenue is displayed, label it separately.

Do not silently subtract refunds or discounts that are not implemented.

## 15.12 Reporting Timezone

Use UTC timestamps for persistence.

Use `Asia/Kolkata` as the initial business reporting timezone, subject to my confirmation.

Convert reporting boundaries correctly.

Use inclusive start and exclusive end timestamps.

Example:

`created_at >= start AND created_at < end`

For financial reporting, prefer successful payment time over order creation time.

## 15.13 Empty Reports

Display:

"No sales in this period"

Return zero-valued metrics instead of an error.

---

# 16. API Design Standards

## 16.1 General Conventions

- Use JSON.
- Use UTF-8.
- Use consistent naming.
- Validate all request bodies.
- Use appropriate HTTP methods.
- Use appropriate HTTP status codes.
- Never expose entities.
- Never expose internal stack traces.
- Never expose credentials.
- Use pagination for growing collections.

## 16.2 Standard Error Response

Use a consistent error structure:

```json
{
  "timestamp": "2026-11-28T10:30:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "path": "/api/cart/update",
  "fieldErrors": {
    "quantity": "Quantity must be zero or greater"
  }
}
```

For unexpected errors, return a generic message.

Log diagnostic details securely on the backend.

## 16.3 API Documentation

Use Springdoc OpenAPI.

Document:

- Endpoints.
- Authentication.
- Request DTOs.
- Response DTOs.
- Validation.
- Status codes.
- Error responses.
- Example payloads.

Swagger UI must work in local development.

Protect or disable API documentation appropriately outside development.

## 16.4 Versioning

Do not introduce a new versioned API prefix without a demonstrated need.

Keep endpoint conventions consistent with this document.

If existing endpoints differ, preserve compatibility where practical and document the decision.

---

# 17. Security Requirements

Security must be enforced throughout the application.

## 17.1 Authentication

- Signed JWTs.
- Expiry validation.
- Revocation support.
- HttpOnly cookies.
- Secure password hashing.
- Generic login errors.
- Login rate limiting.

## 17.2 Authorization

- CUSTOMER and ADMIN roles.
- Backend role checks.
- Resource ownership checks.
- Least privilege.
- No role trust from frontend input.

## 17.3 Input Validation

Validate:

- Usernames.
- Emails.
- Passwords.
- Phone numbers.
- Product names.
- Product prices.
- Quantities.
- Category IDs.
- Order IDs.
- Payment identifiers.
- Date ranges.
- Pagination limits.

## 17.4 Database Security

- Parameterized queries.
- No SQL string concatenation from user input.
- Least-privilege database account.
- Secure configuration.
- No credentials in logs.

## 17.5 Browser Security

- CSRF protection.
- Restricted CORS.
- Appropriate cookie attributes.
- Safe rendering of untrusted content.
- No unsafe HTML injection.
- Appropriate security headers.

## 17.6 Payment Security

- Server-side totals.
- Verified signatures.
- Trusted provider status checks.
- Idempotency.
- Replay protection.
- No payment secrets in React.
- No card data stored locally.

## 17.7 Sensitive Data

Do not log:

- Passwords.
- Password hashes.
- JWTs.
- Authentication cookies.
- Razorpay secrets.
- Payment signatures.
- Database credentials.
- Full sensitive personal data.

---

# 18. Reliability and Performance

## 18.1 Backend Performance

- Avoid N+1 queries.
- Use database pagination.
- Add indexes based on query patterns.
- Avoid unbounded collection loading.
- Keep transactions focused.
- Use timeouts for external payment calls.
- Avoid holding database locks during long network operations.

## 18.2 Frontend Performance

- Avoid unnecessary re-renders.
- Lazy-load routes when beneficial.
- Use appropriately sized product images.
- Handle API loading efficiently.
- Prevent duplicate requests.
- Preserve responsive interactions.

## 18.3 Reliability

Implement safe behavior for:

- MySQL unavailable.
- Razorpay unavailable.
- Invalid JWT.
- Expired session.
- Concurrent cart updates.
- Concurrent stock updates.
- Duplicate payment callbacks.
- Interrupted checkout.
- Missing product images.
- Deleted or inactive products.
- Failed network requests.

## 18.4 Operational Diagnostics

Use structured application logging where practical.

Include request correlation identifiers.

Provide appropriate health checks.

Never expose sensitive configuration through health endpoints.

---

# 19. Testing Strategy

Testing is mandatory.

## 19.1 Backend Unit Tests

Use JUnit and Mockito where appropriate.

Test:

- Registration validation.
- Duplicate account handling.
- BCrypt password verification.
- JWT validation.
- Token revocation.
- Product validation.
- Cart calculations.
- Shipping calculations.
- Quantity limits.
- Order ownership.
- Order status filtering.
- Payment verification logic.
- Report calculations.

## 19.2 Backend Integration Tests

Use Spring Boot Test and MockMvc.

Test:

- Authentication endpoints.
- Protected endpoints.
- Role restrictions.
- Repository queries.
- Database constraints.
- Cart persistence.
- Order persistence.
- Payment state transitions.
- Admin authorization.

Use a controlled test database.

Never point automated destructive tests at my existing application database.

## 19.3 Frontend Tests

Use Vitest and React Testing Library.

Test:

- Login form.
- Registration validation.
- Protected routes.
- Category selection.
- Product cards.
- Cart badge.
- Cart quantity changes.
- Cart totals.
- Orders empty state.
- Orders rendering.
- Admin access restrictions.
- API error handling.

## 19.4 End-to-End Verification

Execute the following workflow:

1. Register a customer.
2. Log in.
3. Browse categories.
4. Add products.
5. Update quantities.
6. Remove a product.
7. Verify cart totals.
8. Open Razorpay Checkout.
9. Complete a test payment.
10. Verify the order is SUCCESS.
11. Verify the purchased items.
12. Verify historical prices.
13. Verify the cart is updated.
14. Open Orders.
15. Log out.
16. Log in as ADMIN.
17. View the business report.
18. Add a product.
19. Verify the product appears in the catalog.
20. Deactivate a product.
21. Verify it disappears from the active catalog.
22. Confirm old orders remain readable.
23. Attempt admin access as CUSTOMER.
24. Confirm access is denied.

## 19.5 Security Tests

Test:

- Unauthenticated requests.
- Expired JWT.
- Revoked JWT.
- Tampered JWT.
- CSRF failures.
- Customer accessing admin APIs.
- Customer accessing another customer's orders.
- Customer changing another customer's cart.
- Client-supplied price manipulation.
- Fake payment signatures.
- Duplicate payment verification.
- Duplicate registration.
- Invalid quantities.
- Malformed input.

## 19.6 Quality Gates

Before completing a module:

- Relevant unit tests must pass.
- Relevant integration tests must pass.
- Frontend tests must pass where applicable.
- No known critical security issue may remain.
- No known data-integrity defect may remain.
- No secrets may be committed.
- API contracts must be documented.
- Relevant user flows must be verified.

Aim for at least 80% automated coverage of critical business and security logic.

Coverage alone is not proof of correctness.

---

# 20. Phase-by-Phase Implementation Plan

Follow this order.

Do not skip dependencies.

## Phase 0 — Repository and Environment Audit

### Tasks

- Inspect repository.
- Inspect Git status.
- Identify existing modules.
- Inspect dependencies.
- Inspect environment configuration.
- Verify installed tools.
- Check MySQL service.
- Inspect existing database names safely.
- Identify potential conflicts.
- Identify missing requirements.

### Deliverables

- Repository inventory.
- Environment report.
- Existing functionality assessment.
- Proposed implementation plan.
- Approval requests for database operations.

### Completion Gate

I understand what exists, what is missing, and what changes are proposed.

Do not modify the database during this phase.

---

## Phase 1 — Architecture and Project Foundation

### Tasks

- Establish frontend and backend structures.
- Configure Maven.
- Configure Vite.
- Configure React Router.
- Configure Material UI.
- Configure API client.
- Configure validation.
- Configure Spring Security foundation.
- Configure Flyway.
- Configure centralized exception handling.
- Configure OpenAPI.
- Configure testing tools.
- Create environment templates.

### Deliverables

- Working frontend startup.
- Working backend startup.
- Documented folder structure.
- Initial tests.
- Secure configuration templates.

### Completion Gate

Both applications start locally without requiring hard-coded secrets.

---

## Phase 2 — Database Foundation

### Tasks

- Review schema design.
- Review existing database.
- Prepare migration scripts.
- Prepare database account permissions.
- Obtain approval.
- Execute approved changes.
- Verify constraints and indexes.

### Deliverables

- Approved schema.
- Flyway migrations.
- Verified database connectivity.
- Database documentation.

### Completion Gate

The database schema matches approved requirements.

No existing data is unintentionally modified.

---

## Phase 3 — Authentication

### Tasks

- User entity and repository.
- Registration API.
- BCrypt password hashing.
- Login API.
- JWT issuance.
- Token revocation.
- Authentication filter.
- Spring Security configuration.
- CSRF configuration.
- Current user API.
- Logout API.
- Registration page.
- Login page.
- Protected routes.
- Authentication tests.

### Completion Gate

Customer registration, login, logout, session validation, and authorization work correctly.

---

## Phase 4 — Product Catalog

### Tasks

- Category entity.
- Product entity.
- Product images.
- Catalog APIs.
- Category filtering.
- Pagination.
- Customer Home page.
- Shared Header.
- Shared Footer.
- Product cards.
- Category navigation.
- Responsive layout.
- Catalog tests.

### Completion Gate

Authenticated customers can browse active categories and products correctly.

---

## Phase 5 — Cart Management

### Tasks

- Cart entity.
- Add to Cart API.
- Cart count API.
- View Cart API.
- Quantity update API.
- Remove API.
- Backend price calculations.
- Shipping policy.
- Cart page.
- Order Summary.
- Badge synchronization.
- Cart tests.

### Completion Gate

Cart functionality works reliably, including ownership, stock checks, totals, and concurrency behavior.

---

## Phase 6 — Payment and Checkout

### Tasks

- Razorpay configuration.
- Order and order item schema.
- Payment attempt tracking.
- Checkout snapshot.
- Payment creation API.
- Razorpay Checkout integration.
- Payment verification API.
- Payment state transitions.
- Inventory strategy.
- Idempotency.
- Reconciliation.
- Payment tests.

### Completion Gate

A successful test payment produces exactly one successful order with correct amounts and items.

Failed or cancelled payments do not produce successful orders.

---

## Phase 7 — Orders

### Tasks

- Orders API.
- Efficient order queries.
- Historical purchase DTOs.
- Orders page.
- Empty state.
- Profile dropdown navigation.
- Post-payment navigation.
- Historical price tests.
- Ownership tests.

### Completion Gate

Customers can view only their own successful orders, newest first, with correct historical information.

---

## Phase 8 — Administrator Features

### Tasks

- Secure admin provisioning.
- Admin Login page.
- Admin Dashboard.
- Product creation.
- Product deactivation.
- Customer lookup.
- Permitted customer updates.
- Daily reports.
- Monthly reports.
- Yearly reports.
- Overall reports.
- Admin authorization tests.

### Completion Gate

All required admin functions work and are inaccessible to customers.

---

## Phase 9 — Integration and Hardening

### Tasks

- Complete end-to-end testing.
- Review authentication security.
- Review payment security.
- Review database integrity.
- Review stock concurrency.
- Review error handling.
- Review API performance.
- Review accessibility.
- Review responsive design.
- Review logging.
- Review dependency vulnerabilities.
- Fix critical defects.

### Completion Gate

All critical customer and administrator workflows pass.

No known critical security or data-integrity defect remains.

---

## Phase 10 — Final Documentation and Handover

### Tasks

- Update ARCHITECTURE.md.
- Create or update README.md.
- Document local setup.
- Document environment variables.
- Document database migration procedures.
- Document test commands.
- Document API contracts.
- Document remaining limitations.
- Document approved architectural decisions.

### Deliverables

- Working local application.
- Complete source code.
- Database migrations.
- Automated tests.
- API documentation.
- Local setup instructions.
- Final implementation report.

### Completion Gate

A developer can understand, start, test, and maintain DigiCart using the repository documentation.

---

# 21. Documentation Requirements

Maintain these documents as appropriate:

```text
ARCHITECTURE.md
README.md
.env.example
docs/
  API.md
  DATABASE.md
  SECURITY.md
  TESTING.md
  DECISIONS.md
  PROGRESS.md
```

## 21.1 ARCHITECTURE.md

This file is the master requirements and architecture document.

Do not silently change requirements.

If an approved architectural decision changes a requirement, update the relevant section and record the reason.

## 21.2 README.md

Include:

- Project overview.
- Prerequisites.
- Windows setup.
- Frontend startup.
- Backend startup.
- Database configuration.
- Environment variables.
- Testing commands.
- API documentation location.
- Known limitations.

## 21.3 PROGRESS.md

Track each phase using:

- NOT_STARTED
- IN_PROGRESS
- BLOCKED
- COMPLETED

Include:

- Current phase.
- Completed tasks.
- Remaining tasks.
- Blockers.
- Verification results.
- Next action.

Do not mark a phase COMPLETED based only on code generation.

---

# 22. Windows Development Commands

Use PowerShell-compatible commands.

## 22.1 Frontend Setup

For a new frontend only:

```powershell
npm create vite@latest frontend -- --template react
cd frontend
npm install
npm run dev
```

If a frontend already exists, inspect it before running setup commands.

## 22.2 Backend Build

From the backend directory:

```powershell
mvn clean verify
```

Run the backend:

```powershell
mvn spring-boot:run
```

If Maven Wrapper exists, prefer the repository's wrapper.

## 22.3 Frontend Tests

```powershell
npm run test
```

Use the actual test script defined in `package.json`.

## 22.4 Backend Tests

```powershell
mvn test
```

## 22.5 Database Configuration

Use environment variables.

Illustrative placeholders:

```text
DB_HOST=localhost
DB_PORT=3306
DB_NAME=digicart_db
DB_USERNAME=digicart_app
DB_PASSWORD=replace_with_local_secret

JWT_SECRET=replace_with_secure_secret

RAZORPAY_KEY_ID=replace_with_test_key
RAZORPAY_KEY_SECRET=replace_with_test_secret
```

Do not assume these accounts or secrets already exist.

Do not create database users without approval.

Do not commit real values.

---

# 23. Acceptance Criteria

The project is acceptable only when the following conditions are met.

## Authentication

- Customer registration works.
- Passwords are securely hashed.
- Duplicate accounts are rejected.
- Login works.
- JWT authentication works.
- Logout revokes access.
- Role restrictions work.
- CSRF protection works.

## Products

- Categories load.
- Products load.
- Category filtering works.
- Images render correctly.
- Prices are accurate.
- Inactive products are hidden.

## Cart

- Products can be added.
- Repeated additions increment quantity.
- Cart count is accurate.
- Quantities can be changed.
- Products can be removed.
- Stock rules are enforced.
- Totals are calculated on the backend.

## Payments

- Razorpay Test Mode works.
- Payment amount is correct.
- Payment signature is verified.
- Duplicate verification is safe.
- Inventory cannot be oversold.
- Failed payments do not complete orders.
- Successful payments create exactly one completed purchase.
- Interrupted payment flows are recoverable.

## Orders

- Only SUCCESS orders appear.
- Only the authenticated customer's orders appear.
- Orders are sorted newest first.
- Historical prices remain correct.
- Product snapshots remain readable.
- Empty state works.
- Post-payment navigation works.

## Admin

- Admin login works.
- Customer access is denied.
- Products can be added.
- Products can be deactivated.
- Historical orders remain intact.
- Customer details can be viewed safely.
- Permitted customer details can be updated.
- Daily reports work.
- Monthly reports work.
- Yearly reports work.
- Overall reports work.
- Reports count only successful purchases.

## Quality

- Frontend tests pass.
- Backend tests pass.
- Integration tests pass.
- Critical end-to-end flows pass.
- No real secrets are committed.
- No known critical security vulnerabilities remain.
- No known data-integrity defects remain.
- Documentation matches implementation.

---

# 24. Decisions Requiring My Approval

The following decisions must not be silently assumed.

| Decision | Proposed Default | Approval Required |
|---|---|---|
| Database name | digicart_db | Yes, before creation |
| Database user | Dedicated least-privilege user | Yes |
| Database schema modifications | Flyway migrations | Yes, for existing DB |
| Store name | DigiCart | Confirm branding |
| Product categories | Not finalized | Yes |
| Sample products | Not finalized | Yes |
| Delivery charge | None (₹0) | Updated by user 2026-11-28 |
| Platform fee | Fixed ₹5 | Approved |
| GST | 0.8% of product subtotal only, excluding platform fee | Approved |
| Reporting timezone | Asia/Kolkata | Yes |
| Administrator provisioning | Secure manual bootstrap | Yes |
| Role modification policy | Restricted | Yes |
| External recovery delivery | Disabled until configured | Yes |
| Live Razorpay payments | Disabled | Explicit approval required |
| Deployment | Not permitted | Explicit approval required |
| Docker | Not permitted | Explicit approval required |

Do not block unrelated, safe development work while waiting for a decision.

Implement independent work first.

Clearly report anything blocked by an unresolved decision.

---

# 25. Final Engineering Standards

I expect the following engineering practices.

## Code Quality

- Readable names.
- Small focused methods.
- Clear separation of concerns.
- Minimal duplication.
- Appropriate abstractions.
- Consistent formatting.
- No unnecessary complexity.
- No dead code.
- No unexplained magic values.

## Data Integrity

- Correct foreign keys.
- Correct unique constraints.
- Correct transaction boundaries.
- Immutable historical purchase values.
- Safe inventory updates.
- Idempotent payment completion.

## Security

- Least privilege.
- Secure credential handling.
- Server-side authorization.
- Server-side validation.
- Safe error responses.
- No exposed secrets.
- Payment verification.

## Maintainability

- Modular architecture.
- Consistent DTOs.
- Documented API contracts.
- Versioned database migrations.
- Automated tests.
- Clear local setup.

## User Experience

- Consistent styling.
- Responsive layouts.
- Accessible forms.
- Clear validation messages.
- Useful loading indicators.
- Meaningful empty states.
- Predictable navigation.
- Accurate monetary displays.

---

# 26. Mandatory Agent Response Format

After every implementation phase, report:

### Phase

Name and number of the phase.

### Status

COMPLETED, IN_PROGRESS, or BLOCKED.

### Implemented

Describe the functionality completed.

### Files Changed

List created, modified, and deleted files.

### Database Changes

Describe proposed or executed database changes.

Explicitly distinguish approved changes from pending changes.

### Tests Executed

List actual commands and results.

Do not invent test results.

### Security Review

Describe relevant security checks.

### Known Issues

List unresolved defects, risks, and limitations.

### Next Phase

Explain what comes next.

### Approval Needed

Ask only for approvals necessary to proceed.

---

# 27. Definition of Done

A feature is DONE only when:

1. Requirements are implemented.
2. Code is reviewed.
3. Input validation works.
4. Authorization works.
5. Error handling works.
6. Database integrity is maintained.
7. Relevant automated tests pass.
8. Relevant manual verification passes.
9. Existing functionality is not broken.
10. Documentation is updated.

The entire project is DONE only when all required modules meet these conditions.

Do not claim production readiness solely because the application runs locally.

Production deployment would require separate infrastructure, secrets management, HTTPS, monitoring, backup, disaster recovery, payment operations, and deployment reviews.

Those activities are outside the current project scope.

---

# 28. Your First Task as My Coding Agent

**Do not begin by generating application code.**

First, perform Phase 0.

Inspect my existing repository and local Windows environment.

Determine:

- What already exists.
- Which modules are implemented.
- Which modules are incomplete.
- Whether the frontend runs.
- Whether the backend runs.
- Whether MySQL is available.
- Whether the proposed database exists.
- Which migrations exist.
- Whether credentials are configured safely.
- Whether the existing architecture conflicts with this document.
- Which approvals are required.

Then provide:

1. A repository and environment audit.
2. A gap analysis against this architecture.
3. A recommended implementation sequence.
4. A list of files you propose to create or modify.
5. A list of proposed database changes.
6. Any questions or approvals needed before proceeding.

Preserve existing work.

Do not reinstall MySQL.

Do not create or modify databases without my approval.

Do not deploy.

Do not introduce Docker.

After completing the audit, begin Phase 1 only when its prerequisites are satisfied.

**Build DigiCart systematically, verify every phase, and prioritize correctness, security, maintainability, and data integrity over implementation speed.**

---

**END OF ARCHITECTURE.md — DIGICART MASTER REQUIREMENTS**
## User-approved implementation addendum — product option variants (2026-11-30)

This addition records the user's later product customization requirement: for footwear, offer UK shoe sizes 6 through 11 and administrator-configurable colours; for watches and other products, admins decide which options apply (for example dial colour, strap colour, strap material, or further suitable attributes). An administrator may define dimensions and values per product. Each generated option combination may have its own inventory, price, image and description. Selecting a combination must refresh the displayed product details and remain associated with cart quantities, checkout stock reservation, and historical order snapshots. This is implemented alongside Phase 8 and does not restrict option dimensions to the examples above.

