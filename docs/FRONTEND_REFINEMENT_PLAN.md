# DigiCart Frontend Refinement Plan

This workstream follows the approved architecture and the design system in `FRONTEND_DESIGN_SPEC.md`. React/Vite remains the storefront; API, data, and integration changes stay in `Backend/`.

## Work stages

| Stage | Scope | State |
|---|---|---|
| 1. Brand and shared navigation | Brand tokens, responsive store header, department navigation, customer route namespace | Complete |
| 2. Product discovery | Home product shelves, search suggestions, collection navigation, responsive listing controls | Complete |
| 3. Product presentation | Product detail layout, footwear sizes/colours, watch attributes, reviews and image galleries | Complete |
| 4. Customer journey | Auth, profile, cart, checkout, orders, empty/error/loading states and responsive polish | Complete |
| 5. Admin experience | Admin dashboard, catalog management, reports and consistent visual language | Complete |
| 6. Quality pass | Responsive layouts, accessibility, performance, broken links and frontend/backend flow review | Implemented; final manual acceptance outstanding |

## Completion status

**Implementation: 100% of the approved frontend refinement scope.** The customer-facing features and their required backend APIs/data are implemented. This is implementation completion, not a claim that external services or every device have been accepted manually. Photo-search image upload still needs a real-image acceptance check; SMTP delivery needs configured mailbox credentials; and a 320px-wide phone review remains to be done.

## Current implementation

- Applied the official navy, copper and champagne palette to shared frontend theme tokens and CSS variables.
- Added the `/DigiCart/...` customer route namespace while preserving redirects from the older customer URLs. Admin routes remain under `/admin`.
- Added a visible store header search field, debounced product suggestions backed by the existing catalog search API, and department links.
- Added a compact brand announcement, Home/Footwear/Watches navigation, and recent searches stored in the browser with a clear-history action.
- Search suggestions and result pages now support category-name matching, price range, stock availability, sorting, and pagination.
- Connected the header photo-search control to JPG/PNG uploads, an image-search API, and ranked product results. Uploaded photos are processed in memory; the backend indexes public HTTPS catalog images asynchronously.
- Restyled collection pages with a marketplace-style collapsible filter sidebar for category, brand, admin-managed options, price, discount, ratings, offers and availability. Smaller screens use a slide-in filter drawer; result count and sorting sit over the product grid.
- Standardized paired shop actions so primary and secondary buttons have equal grid widths, heights and single-line labels in the account, wishlist and mini-cart empty states.
- Added home product shelves populated from the catalog API for Footwear and Watches.
- Added a New Arrivals shelf on the home page, loaded from the catalog API sorted by newest, with discoverable navigation in the store header and footer.
- Added a header mini-cart drawer for signed-in customers. Cart items and totals come from the existing cart API/context; quantity changes and removal use the established cart endpoints. The drawer shows the current ₹5 platform fee and 0.8% GST and does not show a delivery charge.
- Replaced the minimal account card with a branded, responsive account hub. It shows the signed-in customer's profile details, loads up to three latest paid orders from the orders API, links to full order history and order details, supports retry/error/empty states, and provides collection navigation and sign-out.
- Refined product details with a large gallery and thumbnails, clear ratings/review navigation, compact variant selectors, and selected variant stock/price/description/image updates.
- Product variant labels and values remain data-driven from admin-managed catalog variants; unavailable combinations are disabled.
- Unified Razorpay checkout branding with the DigiCart theme token.
- Opened the existing local app and visually checked the homepage, footwear listing, and product details at a 752 × 655 viewport. The debounced search returned the Trail Boots product from the live catalog.
- Catalog endpoints and frontend routes returned HTTP 200. The backend was restarted and Flyway/Hibernate applied and validated migrations through version 20 on MySQL 8.4.13.
- The customer account flow now includes owned address book and wishlist APIs/pages; checkout requires an owned saved address and stores an immutable delivery-address snapshot in the order.
- Catalog discovery now supports brand, minimum rating, genuine markdown/discount, inventory and admin-managed option filters. Best sellers are based on successful order data and are omitted when there is no sales history. The home page also has genuine offer, new-arrival, department and conditional brand shelves.
- Product administration and public product responses support optional brand and original price, enabling accurate offer display.
- Photo-search image upload connects to perceptual image similarity; it is not semantic AI. Uploaded images are processed in memory, while public catalog images are indexed asynchronously.
- The latest responsive collection review at approximately 739px showed filter controls readable and usable. Frontend lint and the production build passed after this documentation update. The backend package build passed earlier in this workstream; a repeat attempt was blocked by a Maven cache lock-file access error outside the project folder.

## Manual acceptance and external configuration

- Try photo search with representative real product photos and verify useful matches against the current catalog.
- Verify first-time registration and password-reset OTP delivery after configuring the support mailbox's SMTP credentials as described in `EMAIL_SETUP.md`.
- Review the storefront at a 320px-wide phone viewport and with keyboard-only navigation/screen-reader tooling.
- Replace preview products and externally hosted demo imagery before real customers use the store. Configure production Razorpay, HTTPS, deployment secrets, backups and monitoring before production launch.

## Premium admin panel specification (new scope)

The original admin refinement stage above covered the implemented dashboard, product creation, customer account updates and reports. The separate premium admin specification expands that scope and is **in progress**, not included in the earlier 100% figure.

- Added a midnight navy admin sidebar with grouped, icon-based navigation and a desktop collapse control; the mobile drawer remains available at narrow widths.
- Added catalog, category, brand, inventory, order, payment, discount, review, customer, report and account-settings views. Data displayed in these views comes from existing authorized APIs or current catalog data.
- Added product search and read-only summary views where the backend currently lacks a management endpoint. The UI explicitly identifies those limitations instead of presenting nonfunctional actions.
- Added a paginated, searchable review moderation table backed by admin-only list and visibility endpoints. Hide/restore changes are audit logged; review responses omit customer contact details.
- Category and brand CRUD, product update/SKU, dynamic category-defined product attributes, product/variant options, and review moderation are now implemented in the codebase. Category admins can define labels, types, required status, choice values, units, filter metadata, and variant dimensions. Product forms consume those definitions; backend validation enforces required fields and allowed choices; customer product details show saved specifications.
- Remaining admin work: connect fields marked filterable to live storefront facets and backend query logic; add inventory adjustment history; complete searchable order/payment operations and eligible fulfillment/refund workflows; coupon/promotion management; store preferences; and final responsive/manual acceptance.
- Flyway V21 and V22 are present in the codebase. V22 adds category attribute schemas and product attribute values. Its application to MySQL has not been confirmed; local MySQL was previously reported as service-running but without a TCP listener on port 3306. Require a startup log showing Flyway V22 before treating the database as upgraded.
- The admin specification cannot be marked complete until those API gaps are implemented where supported by the architecture, followed by responsive browser acceptance.

## Completion rule

Implementation stages are marked complete when their customer flow, API wiring and frontend lint/build checks are implemented. Record real-user/manual acceptance separately: photo search uses perceptual image similarity, and narrow-phone visual acceptance remains open.
