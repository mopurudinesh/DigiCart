# Security and operational boundaries

## Browser authentication

- The API issues a one-hour HS256 JWT in an `HttpOnly` cookie named `authToken`, scoped to `/api` with `SameSite=Lax`. MySQL stores only a SHA-256 token hash and token metadata; passwords are BCrypt-hashed (work factor 12).
- The readable `XSRF-TOKEN` cookie is paired with the `X-XSRF-TOKEN` header for unsafe requests. Fetch `GET /api/auth/csrf` before a write. The frontend API client handles this automatically.
- CORS allows the configured single frontend origin (`FRONTEND_ORIGIN`, local default `http://localhost:5173`) with credentials; wildcard origins are not used. Set `COOKIE_SECURE=true` when serving over HTTPS.
- Customer signup always creates CUSTOMER. Admin sign-in is separate, public admin signup is disabled, and every `/admin/**` API route requires ADMIN authorization. Bootstrap of the first administrator is disabled unless explicitly enabled for the one-time local operator process in [`ADMIN.md`](ADMIN.md).
- Login and registration are rate-limited per process and source address. Deployments with multiple backend instances need a shared limiter and trusted proxy configuration before relying on these limits.
- Signup and customer password-reset codes are generated and HMAC-hashed by the backend, expire after 10 minutes, allow at most five guesses, and are rate-limited with a resend cooldown. Password reset revokes existing sessions. Forgot-password requests use a generic response to reduce account enumeration. SMTP delivery must be configured as described in [`EMAIL_SETUP.md`](EMAIL_SETUP.md).

## MySQL and secret handling

- The app connects as `digicart_app` (scoped data access); Flyway uses the separate `digicart_migrator` account. Hibernate only validates mappings. Flyway clean is disabled.
- Local credentials and JWT signing secret belong in the ignored `Backend/.env.local.properties`. Razorpay credentials stay backend-side. Never commit or paste local secrets or payment secrets.
- Product content entered by admins is validated; remote images are referenced by HTTP(S) URL. Do not treat product descriptions or image hosts as trusted executable content.

## Payment and environment limits

- Current checkout integration is restricted to Razorpay Test Mode keys. Signature, amount, currency, provider order and captured status are checked on the backend; the browser cannot declare a payment successful. No real payment or production merchant activation is implied.
- Local development is HTTP and uses local-only credentials. Production deployment still needs HTTPS, managed secret storage/rotation, backups and restore drills, monitoring/alerting, production payment credentials and reconciliation operations, and review of the applicable privacy and commerce obligations.
- The administrator rate limiter and audit store are application/database scoped. No external SIEM or managed observability has been configured.

See [`AUTHENTICATION.md`](AUTHENTICATION.md), [`CHECKOUT.md`](CHECKOUT.md), and [`DATABASE.md`](DATABASE.md) for implementation details.
