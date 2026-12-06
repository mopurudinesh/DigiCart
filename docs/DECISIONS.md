# DigiCart Architecture Decisions

This file records implementation choices that clarify the master requirements. It does not change approved product requirements.

## Foundation choices

| Area | Choice | Reason / status |
|---|---|---|
| Application shape | Modular monolith | Matches the architecture requirement and keeps local development practical. |
| Frontend | JavaScript, React 19.3.1, Vite 8.4.0, Material UI 9.6.0, React Router 7.18.7 | Follows the required React/Vite/MUI stack. Component code uses `.jsx`; utility modules use `.js`. |
| Frontend forms | React Hook Form 7.92.0, Zod 4.6.7, `@hookform/resolvers` 7.0.9 | Centralized form state and schema validation; feature forms arrive in their phases. |
| Phone validation | `react-phone-number-input` 3.4.18 and `libphonenumber-js` 1.13.17 | Maintained browser input and validation packages required by the PRD. |
| Frontend tests | Vitest 5.1.2, React Testing Library 16.3.3, jsdom 31.0.1 | Initial frontend test setup. |
| Backend | Java release 17, Spring Boot 4.2.0, Maven | Java 17 remains the compilation baseline. Local Maven currently runs on JDK 25.0.4.1. Spring Boot 4.2.0's current system requirements list Java 17 through 27 and Maven 3.6.3+. |
| API documentation | Springdoc OpenAPI 3.2.1 | Springdoc's current compatibility notes support Spring Boot 4. |
| Persistence | MySQL + JPA + Flyway migrations | Required by the master architecture; persistence driver and schema work are deferred to Phase 2. |
| Customer authentication | JWT in HttpOnly cookie with CSRF protection | Required by the master architecture; feature implementation is Phase 3. |
| API conventions | Customer endpoints under `/api`; admin endpoints under `/admin` | Preserves the master document's conventions. Frontend has distinct base URLs for each. |
| Error responses | Stable JSON shape with generic unexpected-error messages | Avoids leaking stack traces or SQL details. |
| Money display | Centralized INR formatter using `Intl.NumberFormat` | Formatting is centralized; prices and totals remain backend-authoritative. |

## Product and operations decisions still pending

- Store name, logo and visual identity remain temporary.
- The user narrowed the store to two departments, Footwear and Watches. The active catalog has seven footwear categories and six watch categories. The footwear selection is men's styles; the home page has no Men/Women switch.
- The user authorized temporary demo inventory for Phase 4. A manual script seeds one clearly named preview product under each of the 13 active subcategories, using placeholder INR prices/stock and representative Unsplash imagery. Replace these values and image sources with verified catalog data before real sales.
- The user later approved product detail pages and customer ratings/reviews. Product details and review reading are public; posting/editing requires a CUSTOMER account and one review is allowed per customer/product. Phase 7 now marks a review as a verified purchase only when a successful order snapshot for that reviewer contains the product.
- Current cart charges: no delivery charge, fixed ₹5 platform fee on a non-empty cart, and 0.8% GST on product subtotal only (excluding fees). Empty carts have no charges. The backend calculates totals.
- Business reporting timezone (proposed `Asia/Kolkata`) needs approval.
- Admin provisioning process needs approval; no default admin is created.
- Phase 8 admin provisioning uses an explicit one-time local environment flag with a strong password; it is disabled by default and skips when an enabled admin exists. Admin UI is reached directly at `/admin/login`, with backend role enforcement on `/admin/**`.
- User-approved product customization: admins configure footwear UK sizes 6–11 and colour, watch-specific values such as dial colour/strap colour/strap material, or any other product-specific option dimensions. Every combination has independent stock and may have a price, image or description override. Selections are preserved in cart and order snapshots.
- The local MySQL 8.4.13 service accepted the backend connection during Phase 4 migration validation.
- The user approved creating `digicart_db`; it uses `utf8mb4` / `utf8mb4_0900_ai_ci`.
- Scoped local database users are provisioned. Migrations V1–V16 are applied; V9 established category hierarchy, V10 focuses active browsing on Footwear and Watches, V11–V12 add product reviews, V13 adds checkout fee/tax snapshots plus inventory reservation and reconciliation fields, V14 adds administrator audit events, V15 adds product variants with variant-aware cart and order snapshots, and V16 adds hashed email OTP challenges.

## Local security baseline

The security filter allows public read-only catalog GET endpoints, health, login, registration and API documentation. Cart and account endpoints require the customer role; admin endpoints require the administrator role. The default generated Spring Security account is suppressed, so startup does not print an automatically generated password. The local CORS origin is restricted to the configured frontend origin, and CSRF protection is enabled.

This is a development foundation, not a production security configuration. Authentication, role authorization, cookie settings, rate limiting and non-development API documentation policy are completed in their specified phases.
