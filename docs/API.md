# DigiCart API reference

Base URLs for local development: API `http://localhost:8080/api`; administrator API `http://localhost:8080/admin`. Requests use JSON. Browser requests include credentials; mutating requests must include the CSRF token described in [`SECURITY.md`](SECURITY.md). Backend-generated prices, totals, roles, and payment states are authoritative.

## Public and customer routes

| Method | Route | Access | Purpose |
|---|---|---|---|
| `GET` | `/api/health` | Public | Process health |
| `GET` | `/api/auth/csrf` | Public | Initialize CSRF cookie and return token |
| `POST` | `/api/users/register` | Public | Start first-time registration and email an OTP |
| `POST` | `/api/auth/register/verify` | Public | Verify OTP and create the customer account |
| `POST` | `/api/auth/register/resend` | Public | Resend signup verification OTP after cooldown |
| `POST` | `/api/auth/login` | Public | Customer email/password sign-in |
| `POST` | `/api/auth/admin/login` | Public | Administrator sign-in; denies non-admins |
| `POST` | `/api/auth/password-reset/request` | Public | Request a customer password reset OTP (generic response) |
| `POST` | `/api/auth/password-reset/confirm` | Public | Verify OTP, change password and revoke active sessions |
| `GET` | `/api/users/me` | Signed in | Current safe account profile |
| `POST` | `/api/auth/logout` | Signed in | Revoke current token and clear auth cookie |
| `GET` | `/api/categories` | Public | Active category hierarchy |
| `GET` | `/api/products?category=&page=0&size=12&sort=newest&minPrice=&maxPrice=&inStock=false&brand=&offers=false&minRating=&minDiscount=&optionName=&optionValue=&q=` | Public | Paged catalog with optional text, price, stock, brand, offer, rating, discount and product-option filters |
| `GET` | `/api/products/best-sellers?limit=8` | Public | Products ranked by paid order-item sales; empty until sales exist |
| `GET` | `/api/products/{productId}` | Public | Product detail and available options |
| `GET` | `/api/products/{productId}/reviews?page=0&size=10` | Public | Paged customer reviews |
| `GET` | `/api/products/{productId}/reviews/mine` | Signed in | Current customer's review, if any |
| `POST` | `/api/products/{productId}/reviews` | CUSTOMER | Create one product review |
| `PUT` | `/api/products/{productId}/reviews/mine` | CUSTOMER | Update own review |
| `GET` | `/api/cart` | CUSTOMER | Current cart and server-calculated totals |
| `GET` | `/api/cart/count` | CUSTOMER | Cart item count |
| `POST` | `/api/cart/add` | CUSTOMER | Add product/variant quantity |
| `PUT` | `/api/cart/update` | CUSTOMER | Change cart quantity |
| `DELETE` | `/api/cart/remove?productId={id}&variantId={id}` | CUSTOMER | Remove a cart line |
| `POST` | `/api/payment/create` | CUSTOMER | Start/reuse checkout; requires `Idempotency-Key` UUID |
| `POST` | `/api/payment/verify` | CUSTOMER | Verify Razorpay checkout result |
| `GET` | `/api/payment/pending` | CUSTOMER | Pending payment status |
| `POST` | `/api/payment/return` | CUSTOMER | Reconcile checkouts after returning from provider |
| `POST` | `/api/payment/{orderId}/reconcile` | CUSTOMER | Reconcile one payment |
| `POST` | `/api/payment/{orderId}/cancel` | CUSTOMER | Close unpaid checkout and release reservation |
| `GET` | `/api/orders?page=0&size=10` | CUSTOMER | Own successful order history |
| `GET` | `/api/orders/{orderId}` | CUSTOMER | Own order detail |
| `GET` | `/api/account/addresses` | CUSTOMER | Own saved delivery addresses |
| `POST` | `/api/account/addresses` | CUSTOMER | Save a delivery address |
| `PUT` | `/api/account/addresses/{addressId}` | CUSTOMER | Update an owned address |
| `PUT` | `/api/account/addresses/{addressId}/default` | CUSTOMER | Set an owned address as default |
| `DELETE` | `/api/account/addresses/{addressId}` | CUSTOMER | Delete an owned address |
| `GET` | `/api/account/wishlist` | CUSTOMER | Own saved products |
| `POST` | `/api/account/wishlist/{productId}` | CUSTOMER | Add product to wishlist |
| `DELETE` | `/api/account/wishlist/{productId}` | CUSTOMER | Remove product from wishlist |

## Administrator routes

Every `/admin/**` endpoint requires an ADMIN session. Writes also require CSRF.

| Method | Route | Purpose |
|---|---|---|
| `GET` | `/admin/dashboard?days=7\|30\|90` | Store performance, trend, categories, inventory and recent orders |
| `GET` | `/admin/products?page=0&size=20` | Product catalog and variants |
| `POST` | `/admin/products/add` | Create product and option combinations |
| `PUT` | `/admin/products/{productId}/variants/{variantId}` | Update option stock, overrides or availability |
| `DELETE` | `/admin/products/delete/{productId}` | Soft-deactivate a product |
| `GET` | `/admin/users?page=0&size=20` | Paged account list |
| `GET` | `/admin/user/getbyid/{userId}` | Safe account detail |
| `PUT` | `/admin/user/modify/{userId}` | Update safe profile/enabled fields |
| `GET` | `/admin/business/daily?date=YYYY-MM-DD` | India business-day report |
| `GET` | `/admin/business/monthly?year=YYYY&month=MM` | Monthly report |
| `GET` | `/admin/business/yearly?year=YYYY` | Yearly report |
| `GET` | `/admin/business/overall` | All-time report |

The detailed behavior and provisioning guide is in [`ADMIN.md`](ADMIN.md). OpenAPI UI is at `http://localhost:8080/swagger-ui.html` while the backend is running.

## Errors

Errors use the JSON shape `timestamp`, `status`, `code`, `message`, `path`, and `fieldErrors`. Clients should use the HTTP status and stable `code`; user-facing copy should not expose server stack traces. Common statuses include 400 validation/input, 401 unauthenticated, 403 role/CSRF denied, 404 missing resource, 409 conflict, 429 rate limit, and 500 unexpected server failure. A generic 500 is logged with a stack trace by the backend; inspect the backend terminal to diagnose it.
