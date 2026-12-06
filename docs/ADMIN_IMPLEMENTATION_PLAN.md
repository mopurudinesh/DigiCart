# DigiCart Admin Panel — Phased Implementation

Frontend screens and interactions live under `Frontend/`. API behavior, validation, authorization, business rules, and persistence live under `Backend/`.

## Phase 1 — Catalog and configurable product fields — IMPLEMENTED

- Category and brand records support creation, editing, enable/disable, and validation.
- Product management supports core listing data, original/current pricing, image URLs, and audit events.
- Categories define their own product fields (text, number, single/multiple choice, yes/no), labels, units, required rules, filter metadata, and variant dimensions.
- Product forms are generated from the selected category schema; the backend validates values and rejects unknown fields.
- Variant options carry SKU, stock, and optional price/image/description overrides. Customer product details display saved specifications.
- Existing references and historical purchases remain intact when catalog records are disabled.

## Phase 2 — Storefront facets and inventory — IMPLEMENTED

- Storefront filter facets are derived from active catalog attributes and applied by backend query logic, including variant dimensions.
- Footwear and watch category presets are editable and do not hard-code category-specific fields into the product form.
- Inventory provides per-variant SKUs, stock adjustments, searchable/paged adjustment history, actor/reason/before-after values, and audit events.
- Admin inventory includes low-stock visibility and a configurable threshold stored in store preferences.

## Phase 3 — Order operations — IMPLEMENTED

- Authorized order search, filters, pagination, and detail views include customer, address snapshot, items, totals, payment references, and event history.
- Paid orders support sequential fulfillment transitions with an audit trail.
- Pending checkout closure first reconciles payment state and does not assume that an uncertain payment failed.
- Customer order data and payment/order history remain protected and immutable where required.

## Phase 4 — Payments and promotions — IMPLEMENTED; provider acceptance pending

- Payment activity is searchable, filterable, and paginated, with safe provider references and no credentials.
- Full refunds are idempotent, require explicit admin confirmation, and record provider results. Uncertain outcomes remain in reconciliation-required state for safe retry.
- Coupon management supports fixed/percentage values, validity, minimum spend, caps, activation, reservation, redemption, and release.
- Checkout validates coupons and computes discount/tax server-side. GST remains 0.8% of discounted product subtotal; the platform fee is excluded and delivery is ₹0.
- A live Razorpay refund has not been exercised; external provider credentials and a successful eligible test payment are needed for that acceptance check.

## Phase 5 — Customers, reviews, and settings — IMPLEMENTED

- Customer search, protected profile/status changes, and customer order history are available to admins.
- Review moderation supports paged listing and hide/restore with audit records.
- Store display name, support email, and low-stock threshold are saved through protected settings APIs.
- Customer responses never expose password hashes, tokens, or provider credentials.

## Phase 6 — Analytics and quality pass — IMPLEMENTED; final acceptance pending

- Dashboard KPIs and trends use saved order/payment data and support 7/30/90-day periods.
- Reports provide daily/monthly/yearly/overall views and CSV export.
- Product and customer tables have search, filters, and pagination; operational views expose explicit loading/error/empty behavior.
- Backend connected to MySQL 8.4.13, validated Flyway schema V1–V27, initialized Hibernate, and logged a successful Spring Boot startup on an ephemeral port.
- Frontend lint and production build passed. Lint retains five existing Fast Refresh warnings in `Frontend/src/app/router.jsx`.
- The ephemeral backend stopped being reachable before the follow-up HTTP probe. Browser-based admin workflow acceptance and live Razorpay refund acceptance remain outstanding; do not treat those as verified by compilation/startup alone.

## Verification policy and remaining acceptance

A phase is feature-complete when its UI and API paths, persistence, validation, and authorization are implemented. Runtime acceptance is tracked separately so external credentials or a browser session do not get confused with missing code. Do not claim a provider transaction or browser workflow was accepted unless it was actually performed.
