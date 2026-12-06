# DigiCart Progress

## Overall completion

**100% — 11 of 11 phases complete** (phases 0–10 counted equally; only a phase that passes its completion gate counts as complete).

`███████████` 100%

## Frontend refinement follow-up

The original engineering phase plan and the separate approved storefront refinement implementation are **100% complete**. Implementation completion is distinct from final manual acceptance and production launch readiness; the open items are listed below.

`██████████` 100% implementation

- Saved the supplied design specification and recorded the staged work in `docs/FRONTEND_DESIGN_SPEC.md` and `docs/FRONTEND_REFINEMENT_PLAN.md`.
- Delivered the DigiCart visual system, responsive navigation, customer routes, search/autocomplete, photo search, Footwear and Watches discovery, and catalog-backed product shelves.
- Product pages use admin-managed option combinations and update selected variant details, price, stock and imagery; reviews and ratings are connected to their APIs.
- Catalog discovery supports brand, rating, price, stock, genuine discount and product-option filters. Offers use original/current prices; best sellers rank paid order sales and stay empty until real sales occur.
- The customer account hub includes profile, recent/full orders, saved addresses and a persistent wishlist. Checkout selects a saved owned address and saves an order-time address snapshot.
- Cart, checkout summary, mini-cart, orders and payment return flows are connected to the server and share the current ₹5 platform fee and 0.8% GST calculation, with no delivery fee.
- Admin UI supports configurable category-specific attributes, variants, brands, inventory, orders, payments, coupons, refunds, reviews, customers, store settings and reports. Migration source now contains V1–V28.
- Collection filters now use marketplace-style collapsible facets on desktop and a slide-in filter drawer on small screens. Paired shopping actions use matching widths and heights across wishlist, account and mini-cart empty states.
- Latest push-readiness check: frontend lint exits successfully with advisory warnings, all 9 frontend tests pass, and the Vite production build succeeds. Backend compiles and packages; all 30 backend tests pass against the isolated H2 profile.
- Git repository initialized locally on `main`; local files are ready for a remote after the staged-file review. Secret-pattern checks found no live-key/private-key patterns in source; local env files, build output, Maven targets, and logs are excluded by `.gitignore`.
- Production deployment is not complete. A local MySQL startup previously validated through V27; migration V28 is in source and will apply when Flyway runs on the database profile. Hosting, HTTPS, production secrets, backups, monitoring, live payment enablement, and manual acceptance remain deployment work.
- Manual acceptance still needed: try photo search with representative real product photos, verify email OTP after SMTP mailbox configuration, and review narrow phone and accessibility behavior. Production credentials, hosting, HTTPS, backups and monitoring are also deployment work, not unfinished local implementation.

## Current phase

**All planned phases complete — handover ready.**

## Phase tracker

| Phase | Status | Purpose and completion gate |
|---|---|---|
| 0. Repository and Environment Audit | COMPLETED | Inventory current code, tools, configuration, services and database visibility. Complete when the existing state and constraints are documented. |
| 1. Architecture and Project Foundation | COMPLETED | Create the React/Vite/MUI frontend and Spring Boot foundation, shared API/error conventions, security baseline, documentation and initial tests. Complete when both apps start locally without hard-coded secrets. |
| 2. Database Foundation | COMPLETED | Approved MySQL schema, Flyway migrations, verified constraints/indexes, least-privilege accounts and app connectivity. |
| 3. Authentication | COMPLETED | Customer registration/login/logout, cookie JWT, CSRF, roles, protected routes and tests. |
| 4. Product Catalog | COMPLETED | Categories, products, images, browsing APIs and responsive catalog UI. |
| 5. Cart Management | COMPLETED | Persistent customer cart, server totals, stock checks, approved charges and cart UI. |
| 6. Payment and Checkout | COMPLETED | Razorpay test checkout, signature verification, idempotency, inventory and recovery. |
| 7. Orders | COMPLETED | Successful purchase history with ownership checks and immutable snapshots. |
| 8. Administrator Features | COMPLETED | Secure admin access, product/variant/customer management, business reports and operator provisioning. |
| 9. Integration and Hardening | COMPLETED | End-to-end, security, reliability, accessibility and responsive verification. |
| 10. Final Documentation and Handover | COMPLETED | Setup, API, database, security, testing and final handover docs match the implementation. |

## Phase 0 audit findings

- `Frontend/` and `Backend/` were empty; there was no existing functionality, migration history, or environment file to preserve.
- `C:\DigiCart` is not currently a Git repository.
- Node.js 24.15.0, npm 11.12.1 and Maven 3.10.0 are available. Maven reports Java 25.0.4.1.
- During the Phase 0 shell audit, service inspection was restricted and `localhost:3306` was not reachable, so the service state and existing database names could not be confirmed then. The later Workbench connection and read-only Phase 2 inventory are recorded below.
- No application or database/payment environment variables or MySQL login option files were found by the audit. No credentials were printed.
- Ports 8080 and 5173 were not accepting connections during the audit.
- No database was created or modified during Phase 0.
- `java -version` did not return promptly in the shell, but `mvn -version` confirmed the active runtime: Java 25.0.4.1.

## Phase 1 work log

- Saved the supplied 3,175-line architecture document verbatim as `ARCHITECTURE.md`; its SHA-256 matches the supplied file.
- Created the Vite JavaScript React scaffold and installed Material UI, React Router, React Hook Form, Zod, phone input/validation, Vitest and React Testing Library.
- Added a temporary, text-based storefront shell, shared MUI theme, routing, centralized credentialed API client, INR formatter, environment templates and tests.
- Started the Spring Boot backend foundation with security defaults, CORS/CSRF configuration, centralized API error responses, OpenAPI, Flyway dependency, health endpoint and an initial JUnit test.
- Database connectivity, JPA, MySQL driver and migrations are deferred to Phase 2 so the app setup does not modify or assume any database.

## Phase 2 work log

- The user connected MySQL Workbench to the existing `MySQL84` instance and authorized creating the proposed `digicart_db` database.
- Read-only inventory showed existing schemas `college_db`, `mydatabase`, `salesdb`, `store_rating`, `sys` and `world`; `digicart_db` was absent.
- Created `digicart_db` with `utf8mb4` character set and `utf8mb4_0900_ai_ci` collation.
- Verified the result with `SHOW CREATE DATABASE`: MySQL returned the expected database, character set and collation.
- Prepared six Flyway migrations for users, JWT tokens, catalog, cart, orders/order-item snapshots and payment attempts. They create new objects only and contain no `DROP`, `ALTER`, seed data or writes outside `digicart_db`.
- Documented proposed least-privilege local accounts: a data-only `digicart_app` account and a separate `digicart_migrator` with schema-creation privileges limited to `digicart_db`.
- Added database-profile configuration and a one-time command-line Flyway bootstrap script that prompts securely for the root password and clears temporary credential environment variables on exit.
- First bootstrap attempt connected to MySQL but failed while starting a non-web Spring context because the web-only security filter required `HttpSecurity`.
- Corrected the bootstrap by using Spring Boot's Flyway starter and limiting the security configuration to servlet web applications.
- The user reran the CLI bootstrap. The backend connected to MySQL 8.4.13, initialized and shut down successfully.
- The user verified the database contains all nine application tables plus `flyway_schema_history`; versions 1–6 all report `success = 1`.
- The user's read-only information-schema query confirmed the expected primary, unique, foreign-key and check constraints, plus the planned indexes. All 16 CHECK constraints are enforced.
- Index review identified `idx_products_category_id` as redundant with the leading `category_id` column in `idx_products_category_active`; prepared V7 to remove it without rewriting applied V3.
- User said to continue Phase 2 after reviewing the documented cleanup and account plan. The CLI bootstrap is prepared to apply V7, create both local accounts with the documented grants, and generate ignored local credentials. No user or grant has been created yet; application-account connectivity remains before the Phase 2 completion gate.
- The user reran the approved bootstrap. Startup with the normal database profile succeeds using the local account file; Flyway validates seven migrations and reports schema version 7, confirming the application and migrator credentials connect.
- Phase 2 complete: all nine application tables exist, V1–V7 are tracked, all verified CHECK constraints are enforced, the redundant index was removed by V7, and the least-privilege local accounts are provisioned. No customer data or seed rows have been added.

## Phase 3 work log

- Implemented customer registration with first name, last name, email, password and optional E.164 phone validation. Password rules are 8+ characters with an uppercase letter, number and special character. Registration always assigns CUSTOMER and does not accept roles.
- Added BCrypt password hashing, email-only sign-in, generic invalid-credential responses and a one-hour HS256 JWT cookie (`HttpOnly`, `SameSite=Lax`, `/api` path, configurable `Secure`). JWTs are never stored in browser storage; MySQL holds only a SHA-256 token hash, JWT ID, creation/expiry and revocation times.
- Added database-backed cookie JWT validation, `/api/users/me`, logout/revocation, administrator route authorization, CSRF double-submit protection and credentialed CORS restricted to the configured frontend origin.
- Added login and registration limits (10 per 15 minutes and 5 per hour per source address). This first implementation is per-process; multi-instance deployments need a shared limiter.
- Added React auth state, customer registration/login forms, protected account route and home-page redirects after successful registration/login. Customer screens omit admin features. Password recovery stays disabled without an approved email/SMS provider; no public admin account creation is exposed.
- Added Flyway V8 to migrate existing usernames to first/last name columns and remove username from customer accounts.
- Fixed MySQL token-expiry timestamps by using UTC consistently and writing token creation/expiry timestamps together. Registration failures are no longer mislabeled as duplicate-email errors.
- Added isolated H2 tests for registration, duplicate accounts, email login, safe account responses, session access and logout revocation. These tests do not touch MySQL.
- Local startup is manual in two PowerShell windows for the MySQL-backed API and storefront.
- Added [`docs/AUTHENTICATION.md`](docs/AUTHENTICATION.md) with endpoint, cookie, recovery and local-testing details.

## Phase 4 work log

- Added catalog category, product and product-image entities, repositories, DTOs, read-only customer endpoints, category filtering, bounded pagination, safe sort choices and batch image URL loading.
- Added authenticated storefront browsing with responsive category and subcategory navigation, remote category artwork, product cards, stock indicators, sorting, pagination, and loading/error/empty states. Cart actions remain disabled until Phase 5.
- Added Flyway V9 for a parent-child category hierarchy and stable department ordering. It initially established broad categories before the user narrowed the store niche.
- Added backend catalog tests for auth protection, active category handling, subcategory filtering, pagination, sorting, image order and stock state.
- The catalog implementation initially used the empty state while waiting for product data approval; the user later authorized demo products, which were added via the explicit seed script below.
- After the user narrowed the shop to Footwear and Watches, added Flyway V10 to deactivate the broad placeholder categories and activate 2 departments with 13 subcategories.
- Updated `Backend/scripts/seed-demo-catalog.sql` to add one clearly named demo product per active subcategory, with placeholder INR prices, stock, descriptions and representative images. The script is separate from application startup and Flyway.
- The home page now starts with a five-poster slider, then Footwear and Watches collection buttons. Choosing one reveals its subcategories; each opens a dedicated browse page with sorting, pagination, images, stock state and loading/error/empty states. Demo data is visibly labeled as placeholder content.
- Phase 4 completion gate passed: signed-in customers can browse the focused active categories and products correctly.
- Follow-up approved enhancement: product images/titles open a dedicated product details page with image gallery, description, stock, price and rating summary. Customers can create or edit a rating/review; anonymous visitors can read all customer reviews. Review identities are partially anonymized, one review per customer/product is enforced, and purchase verification waits for the Orders phase.
- Added Flyway V11 to create the product review table without modifying existing catalog, cart, customer or order data.
- Added Flyway V12 to align the review rating column with the entity's integer type after real MySQL schema validation caught the mismatch. Both review migrations applied successfully; no existing records were changed.

## Phase 5 work log

- Reused the existing `cart_items` schema from V4; no new migration or destructive database change was needed.
- Added a customer-owned cart entity/repository and authenticated CUSTOMER-only APIs: add, view, update, remove and quantity count. User IDs come only from the authenticated principal.
- Cart mutations lock the customer row to serialize concurrent additions and preserve one row per customer/product. Database uniqueness remains the final duplicate-row guard.
- Add/update operations reject inactive or unavailable products and enforce current stock. Cart changes do not reserve stock; checkout must revalidate stock.
- Added server-side decimal calculations for subtotal, fixed ₹5 platform fee, and 0.8% GST on product subtotal only. Delivery was initially configured at ₹45, then removed per the user's later instruction. Empty carts have no charges. All charges are centrally configured in the backend.
- Added a responsive protected `/cart` page with quantity controls, item removal, order summary, error/retry and empty states. Checkout remains disabled for Phase 6.
- Enabled product-card Add to Cart buttons and a shared customer cart context; the header badge refreshes from server cart totals after mutations. Client requests are serialized to keep badge state consistent.
- Added backend tests for unauthenticated access, cart ownership, duplicate additions, count, image/product fields, fee/tax arithmetic, stock limits, zero-quantity removal and concurrent adds.
- Phase 5 completion gate passed: customer cart mutations, ownership, stock checks, server totals, and per-customer concurrency behavior are implemented and verified.

## Verification

- Phase 6 implementation: added Test Mode-only Razorpay server integration, server-priced immutable checkout snapshots, paise-exact payment amounts, idempotent and resumable checkout, stock reservation, signature plus provider-side captured-payment verification, cart-safe recovery endpoints, and the customer checkout UI. MySQL applied migration V13 successfully, and Hibernate validated all mapped tables at startup. Test Mode Key ID and secret are configured in the ignored backend local properties file (values were not displayed). On 2026-11-30, backend tests passed (19 total, including checkout pricing, stock reservation, authentication and captured-payment confirmation); frontend lint, tests (6) and production build passed. The Phase 6 gate remains open until one successful Test Mode payment is completed end to end.
- Phase 6 completion: on 2026-11-30, the user completed a successful Razorpay Test Mode checkout. Read-only MySQL verification confirmed exactly one `SUCCESS` order (#4) for ₹2,523.99, exactly one matching successful Razorpay payment attempt, no active inventory reservation, and zero remaining cart quantity for the purchased product. The saved bill is consistent with a ₹2,499.00 subtotal, ₹5.00 platform fee, ₹19.99 GST (0.8% of product subtotal, rounded to paise), and ₹0 delivery. Backend tests passed (19 total); frontend lint, tests (6), and production build passed. Phase 6 completion gate passed.
- Phase 7 implementation: added customer-only paginated order-history and owned-order-detail APIs. The API lists successful orders newest paid first, caps page size at 50, returns indistinguishable 404s for missing, non-successful or other-customer orders, and batches purchase line loading. DTOs use saved checkout snapshots and bill values rather than current catalog prices. Review DTOs now compute `verifiedPurchase` from successful purchase snapshots; the customer cannot set that flag.
- Added the protected `/orders` history page with newest-first cards, item previews, pagination and empty/error states; `/orders/:orderId` displays the saved receipt and bill. Added **My orders** to the profile menu and a **View order** action after payment. No migration was required.
- Phase 7 verification on 2026-11-30: backend suite passed all 24 tests, including owner isolation, successful-only filtering, newest-first pagination, page-size bounds, historical-price snapshots, and verified-purchase status only from successful matching orders. Frontend lint passed, all 9 tests passed and production build passed. Live database-profile backend health returned HTTP 200; unauthenticated `/api/orders` returned HTTP 401; storefront returned HTTP 200. Phase 7 completion gate passed.

- Current frontend verification: `npm run lint` passed, `npm test` passed (9 tests), and `npm run build` passed. Vite served `/` and the home page module with HTTP 200 during earlier phase verification.
- Current backend verification: all 28 tests pass, covering authentication, admin boundaries/reports, catalog, product options, cart, checkout and order history. The database-profile backend starts on MySQL 8.4.13, Flyway validates through V15, and Hibernate validates the mapped schema.
- Dependency install reported zero npm audit vulnerabilities at install time.
- MySQL port check: not reachable on port 3306 during Phase 0, before the Workbench connection was used.
- Database foundation: `SELECT SCHEMA_NAME ... WHERE SCHEMA_NAME = 'digicart_db'` returned 0 rows before creation; `CREATE DATABASE` affected 1 row; `SHOW CREATE DATABASE` returned the expected settings.
- Database migrations: user-run `SHOW TABLES` confirmed 9 application tables plus Flyway history; startup validated through V10. V9 initially added hierarchy, and V10 now restricts active browse categories to Footwear and Watches with 13 subcategories. User-run information-schema output confirmed prior constraints and indexes; all 16 Phase 2 CHECK constraints are enforced.
- Phase 4 verification: frontend lint, 2 existing frontend tests and production build passed. Backend `mvn -o test` passed all 7 tests, including catalog access, nested categories, product filtering, sort/pagination, image ordering and stock availability. A temporary backend on port 8081 started successfully against MySQL at V9; `/api/health` returned 200 and unauthenticated `/api/categories` returned 401 as intended. The temporary instance was stopped.
- Demo data verification before the niche update returned 33 preview products and images. The focused seed script is applied with 13 products and images, one under each active subcategory.
- Post-redesign verification: MySQL reports Flyway V10 successful, 2 active departments, 13 active subcategories, 13 active preview products and 13 images. The refreshed Chrome page shows only Footwear and Watches side by side; selecting Smartwatches shows its single matching product.
- Database connectivity: the standard `database` profile started using `digicart_app` and `digicart_migrator`; Flyway validation and datasource connection completed.
- Authentication: 2 H2 authentication-flow tests pass within the 7-test backend suite. Frontend lint, 2 frontend tests and production build pass; Vite notes that the Material UI bundle exceeds its advisory size threshold.
- Post-authentication MySQL check: Flyway validated V1–V8, Hibernate validated first/last-name mappings, and registration, email login and current-user lookup returned HTTP 201/200/200. The temporary synthetic verification account was deleted immediately afterward.
- Phase 5 verification: backend `mvn -o test` passed all 12 tests (5 cart tests included); frontend lint passed, all 3 frontend tests passed and the production build passed. Live checks returned HTTP 200 for backend health and public catalog, including 6 Watches subcategories, HTTP 401 for unauthenticated cart access as required, and HTTP 200 for the Vite storefront. No MySQL migration was needed.
- Product details/reviews verification: backend `mvn -o test` passed all 14 tests; frontend lint, all 5 tests and production build passed. MySQL applied migrations V11 and V12; startup validates all mapped tables and the live backend remains running on port 8080. Live product details and review reads returned HTTP 200; signed-out review submission and cart access correctly return API HTTP 401; storefront product URL returned HTTP 200. Guest add-to-cart now routes to sign-in, expired sessions are cleared and routed to sign-in, and product cards/details offer quantity plus/minus controls. Products show real customer ratings and reviews, or “No reviews yet” where none exist.
- Add-to-cart follow-up: the signed-in user was verified as a CUSTOMER. The 403 was caused by a stale CSRF header after token rotation. Every write request now fetches a fresh CSRF token first. The frontend suite passes all 6 tests (including token freshness), lint passes, and production build passes. The live Chrome storefront successfully added a product, displayed quantity controls, and removed the test item; cart count returned to zero.
- Cart pricing update: GST is 0.8% of product subtotal alone; platform fee is excluded from its base. Delivery charge is now ₹0 per the user's latest instruction and is hidden from the cart summary. Backend charge tests updated to verify the totals.

## Phase 8 work log

- Added a separately authenticated administrator sign-in at `/admin/login`; no admin link or role controls appear in customer navigation. Customer accounts are explicitly denied at admin login and `/admin/**` APIs enforce `ROLE_ADMIN` server-side.
- Added an **Admin login** button beneath **Create an account** on the customer sign-in page. The user-requested admin account is now provisioned in MySQL and verified as enabled with the ADMIN role; credentials are not stored in source files or project documentation.
- Added opt-in, one-time administrator provisioning. No default account is seeded. Bootstrap requires an 8–72 character password with uppercase, lowercase, numeric and special characters; it rejects collisions with customer accounts and is disabled unless explicitly enabled for startup. Instructions are in [`docs/ADMIN.md`](docs/ADMIN.md).
- Built the protected admin workspace with overview, product catalog, customer management and daily/monthly/yearly/overall sales reports. Product/customer changes create audit records. Customer edit endpoints never return password/token data or permit role changes; disabling the last enabled admin is blocked.
- Added product variants with independent stock and optional price/image/description overrides. Footwear suggests UK 6–11 and colour; watches suggest dial colour, strap colour and material. Admins can edit dimensions and values and create product-specific option combinations. Customer selections update the product display and persist through cart, checkout reservations and immutable order snapshots.
- Added Flyway V14 for administrator audit events and V15 for product variants plus variant-aware cart uniqueness and order snapshots. On database-profile startup Flyway applies these forward-only migrations; schema validation is required before the app starts.
- Fixed report aggregate result handling after the integration test exposed Hibernate returning a single row as an array, and made CSRF bean registration explicit/public so the token cookie and filter use the same repository. Customer registration/login CSRF flow remains covered.
- Frontend lint, frontend tests and production build pass. Backend tests pass after the Phase 8 fixes. The admin API, customer denial, report endpoint, and customer registration CSRF flow have integration coverage using an isolated H2 test database.
- Phase 8 completion gate passed. MySQL 8.4.13 applied V14 and V15 successfully on 2026-11-30. Flyway validated all 15 migrations; Hibernate initialized and validated the schema; the ephemeral backend check was then stopped. The migrations did not seed an admin account.

## Phase 9 work log

- Started the MySQL84 service and launched the database-profile backend and Vite frontend. Backend startup connected to MySQL 8.4.13, validated the Flyway schema through V15 and initialized Hibernate with schema validation enabled. The storefront is available at `http://localhost:5173/` and the API at port 8080.
- Frontend checks on 2026-12-05: `npm run lint` passed; `npm test` passed (5 files, 9 tests); `npm run build` passed.
- Backend checks on 2026-12-05: `mvn -o test` passed all 28 tests (0 failures/errors). Maven needed elevated access to its existing local cache lock outside the project workspace; no project secrets were displayed.
- Live integration checks: storefront HTTP 200; `/api/health` HTTP 200; `/api/categories` HTTP 200 with Footwear and Watches; unauthenticated `/api/cart` and `/admin/dashboard` both HTTP 401. In the browser, selecting Footwear showed all seven subcategories and opening Sandals displayed its one matching demo product.
- Browser review confirmed the customer sign-in screen exposes a separate Admin login entry, the admin sign-in page explains that admin accounts are operator-provisioned, and both pages render without navigation errors. The storefront has been left open at its home page.
- Initial source review confirmed stateless JWT cookies, BCrypt password hashing, role-protected admin and customer routes, CSRF protection for writes, CORS restricted to the configured frontend origin, Flyway clean disabled, and Hibernate schema mode `validate`.
- Finished Phase 9 on 2026-12-05. The 28 backend tests cover admin/customer authorization, checkout capture/cancel/return recovery, order ownership and historical snapshots. Frontend checks pass: lint, 9 tests and production build. Live customer/admin guards and catalog navigation were confirmed in the browser; keyboard focus reached the storefront link and both admin sign-in fields; accessibility trees expose labeled controls and page landmarks. Responsive breakpoints were reviewed in the stylesheet for storefront 720px/380px and admin 1100px/900px/820px/650px layouts.
- `npm audit --omit=dev --audit-level=high` and full `npm audit --audit-level=high` both found 0 vulnerabilities. OWASP Dependency-Check 13.0.0 could not update the NVD feed because no NVD API key is configured. As an alternative, the resolved Maven dependency graph (147 coordinates) was queried against OSV; it found vulnerable transitive `org.json:json 20231013`, `okhttp 3.10.0` and `okio 1.14.0`, all from `razorpay-java 1.4.10`. `Backend/pom.xml` now overrides JSON-java to 20260719 and OkHttp plus logging-interceptor to 4.12.1. Re-running the OSV query found 0 advisories across all 147 resolved coordinates, and the full backend suite passed all 28 tests after the overrides.
- Restarted the database-profile backend with the patched dependencies. MySQL 8.4.13 connected, Flyway/Hibernate initialized, storefront and health/catalog endpoints returned HTTP 200, and unauthenticated cart/admin endpoints returned HTTP 401. The storefront remains available at `http://localhost:5173/`.
- Phase 9 completion gate passed: no known critical security or data-integrity defects remain. Limits: responsive behavior was reviewed from the defined breakpoints but not measured with an emulated mobile viewport; no external screen-reader or standalone WCAG audit was run; the OWASP NVD scan requires an API key, so OSV was used; no new interactive Razorpay payment was initiated during this hardening pass (the prior successful Test Mode payment and mocked payment/recovery integration tests remain the evidence).

## Phase 10 work log

- Reconciled setup instructions with the two-terminal Windows workflow and `npm.cmd` usage; the documented Vite bind is loopback-only.
- Added API route and error reference, security/operational boundaries, and testing/handover guide. Updated database docs to describe V1–V15 and the separate application/migrator accounts.
- Corrected authentication docs to email-only login and checkout/order docs to the current bill: ₹0 delivery, ₹5 platform fee, and 0.8% GST on product subtotal only.
- Updated the architecture decision and README links to match implemented product variants, administrator audit, and current migration version.
- Fixed the admin dashboard's customer aggregate handling. The native query returns a list of rows, but its repository method exposed the result as one `Object[]`; Hibernate nested the row array, and the service attempted to cast that nested row to `Number`. The repository now returns `List<Object[]>`, and the service reads its first aggregate row consistently with the other report queries.
- Replaced a stale DigiCart backend process that was occupying port 8080. The current backend connected to MySQL 8.4.13, validated all 15 migrations, and started successfully. Authenticated live request to `/admin/dashboard?days=30` returned HTTP 200 with period dates, 14 active products and 4 recent orders; no admin credential values were printed.
- Phase 10 documentation and runtime handover gates are met. Frontend remains listening on port 5173; backend is listening on port 8080.

## Next action

No original planned phase remains. Continue the separate storefront refinement workstream with the customer journey, product presentation, admin visual consistency and remaining phone-width/accessibility review. Replace preview catalog data before real sales; production hosting, live payment credentials, HTTPS, managed secrets, backups and monitoring remain future operational work.

## Post-handover enhancement: email OTP

- New customer registration now stores a pending registration challenge and does not create an account or session until a valid email OTP is submitted. After successful verification, the customer sees a brief animated registration confirmation and is sent to sign in.
- Added customer password recovery by email OTP. Reset requests use a generic response, only CUSTOMER accounts are eligible, and changing a password revokes existing sessions.
- OTPs are six digits, HMAC-hashed at rest, expire after 10 minutes, permit five attempts, and have resend throttling. Flyway V16 applied successfully to MySQL 8.4.13, and Hibernate validated the new challenge table.
- Frontend lint and production build pass; backend main-source compilation succeeds. Live backend health returned successfully. With no SMTP credentials configured, a signup request to a non-deliverable `.invalid` address returned the expected safe HTTP 503 and did not issue a code. Configure the support mailbox in ignored `Backend/.env.local.properties` as described in [`docs/EMAIL_SETUP.md`](docs/EMAIL_SETUP.md) before expecting real emails.

## Post-handover enhancement: visual product search

- Added Flyway V17 to store perceptual hashes for catalog images. The migration applied successfully to MySQL 8.4.13; Hibernate validated the schema and the backend connected successfully.
- Added a scheduled indexer for public HTTPS catalog image URLs with bounded image size, raster-only decoding, and public-address checks.
- Added `POST /api/products/image-search` and a customer JPG/PNG upload flow from the header camera button to ranked catalog matches. Customer uploads are processed in memory and are not saved.
- Frontend production build and backend Maven package build succeeded. The backend was restarted on port 8080 and the photo-search page was opened in the browser.
- This first version uses perceptual image hashing for visual similarity, not semantic AI. Manual image-upload acceptance and mobile review remain part of the frontend refinement workstream.

## Post-handover enhancement: premium admin workspace (in progress)

- Reworked the admin shell to use the requested navy/copper palette, grouped management navigation, collapsible desktop sidebar, and responsive mobile drawer.
- Added product search and data-backed views for categories, brands, inventory, orders, payments, markdowns, reviews, and administrator account settings. Existing APIs remain protected under the admin role.
- Added paginated admin review listing and hide/restore moderation. Visibility changes are recorded in the existing administrator audit log, and the endpoint returns no customer email or phone data.
- Kept unsupported actions read-only and labeled gaps rather than adding controls that cannot save. The premium admin specification remains in progress; searchable order/payment operations, eligible fulfillment/refunds, coupon promotions, store settings, inventory history, and final responsive acceptance remain open.
- Earlier, the full backend suite exposed OTP timestamp and checkout-address test-fixture defects. Those are fixed: OTP challenge timestamps are initialized consistently in JPA/H2 and checkout tests now provide their saved delivery address. The full backend suite currently passes all 30 tests.

## Premium admin progress update — 2026-12-05

- Added configurable category product fields with labels, supported types (text, number, single/multiple choice, yes/no), units, required rules, filter metadata, and variant-dimension configuration. Product entry uses category definitions rather than shoe/watch-specific hardcoding.
- Product create/edit forms render specifications from the selected category. Backend validation checks required values, number/boolean formats, allowed choices, and rejects keys not defined by that category. Variant combinations are generated from category-configured choices.
- Saved specifications are returned by the customer product-details API with category labels and units, then displayed on the product page.
- Added Flyway V22 (`category.attribute_schema`, `product.attribute_values`). Backend packaging and frontend lint/production build pass. Lint still reports the existing Fast Refresh warnings in `Frontend/src/app/router.jsx`.
- The user confirmed MySQL84 is running and port 3306 is reachable. Flyway applied V21 and V22 successfully; a later backend startup also applied V23, and Hibernate validated the mapped schema.
- Phase 2 work adds public facets derived from active product attributes, exact server-side attribute filters (including variant dimensions), per-variant SKU fields, and a protected adjustment API with nonzero deltas, stock bounds, reasons, actor, before/after values, searchable/paged history, and admin audit events. The frontend now has matching filters and an inventory adjustment/history view.
- Phase 2 implementation is underway. Frontend lint/build and backend package compilation passed before final cleanup; one additional lint pass and runtime endpoint acceptance remain open.

## Premium admin phased completion update — 2026-12-05

This section supersedes the earlier “premium admin workspace (in progress)” status above. The detailed current tracker is [`docs/ADMIN_IMPLEMENTATION_PLAN.md`](docs/ADMIN_IMPLEMENTATION_PLAN.md).

- Phase 1 — Catalog and configurable product fields: IMPLEMENTED.
- Phase 2 — Storefront facets and inventory: IMPLEMENTED.
- Phase 3 — Order operations: IMPLEMENTED.
- Phase 4 — Payments and promotions: IMPLEMENTED; live Razorpay refund acceptance is still pending an eligible Test Mode transaction/provider check.
- Phase 5 — Customers, reviews, and store settings: IMPLEMENTED.
- Phase 6 — Analytics, exports, and quality pass: IMPLEMENTED; browser-based admin workflow acceptance remains pending.
- Backend package compilation succeeded earlier in this pass. MySQL 8.4.13 accepted Flyway migrations through V27, Hibernate initialized, and the backend logged a successful Spring Boot start. The dynamically assigned port stopped responding before a follow-up HTTP health probe, so sustained availability is not verified.
- Frontend `npm run lint` and `npm run build` both passed. Lint still reports five Fast Refresh warnings in `Frontend/src/app/router.jsx`.
- Tests were not run during this continuation. No live refund or authenticated admin UI session was exercised; those require separate acceptance before claiming end-to-end verification.

## Admin visibility and API error follow-up — 2026-12-05

- Forced high-contrast navy background, readable navigation labels/icons, and selected-item styling for both the desktop sidebar and mobile drawer. The mobile drawer now has a bounded width and its own scrollable navigation area.
- Admin loading errors now include the missing API path for HTTP 404 and instruct the operator to restart the backend on port 8080, instead of showing only “The requested resource was not found.”
- Frontend lint and production build pass after this fix. The local environment currently has no listeners on ports 5173, 8080, or 3306, so live browser/API confirmation could not be repeated here.
- Follow-up diagnosis: the actual elevated process check found a stale DigiCart Java application holding port 8080. It was stopped and replaced with the current database-profile backend. Startup connected to MySQL 8.4.13 and validated Flyway V1–V27. Elevated HTTP checks returned 200 for `/api/health` and 401 (expected without an admin session, proving the routes are registered) for `/admin/categories`, `/admin/brands`, `/admin/payments`, `/admin/orders`, `/admin/coupons`, `/admin/settings/store`, and `/admin/inventory/adjustments`. Vite reports its existing dev server on port 5173, so the user can hard-refresh the page to load the sidebar styling and current API connection.
