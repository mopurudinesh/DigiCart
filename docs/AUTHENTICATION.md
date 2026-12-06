# DigiCart authentication

## Browser flow

- `GET /api/auth/csrf` initializes the readable `XSRF-TOKEN` cookie before unsafe requests.
- `POST /api/users/register` starts registration and emails a one-time code. No customer account or session is created yet.
- `POST /api/auth/register/verify` creates a CUSTOMER account after validating that code. The customer then signs in normally.
- `POST /api/auth/register/resend` sends a replacement code after the resend cooldown.
- `POST /api/auth/login` accepts the account email and password and returns safe account data.
- `GET /api/users/me` validates the browser session and returns the current account.
- `POST /api/auth/logout` revokes the active token and expires its cookie.

The one-hour JWT is held only in an HttpOnly `authToken` cookie scoped to `/api`; the database stores its SHA-256 hash, JWT ID, expiry and revocation time. Passwords use BCrypt with work factor 12. Public registration cannot set a role. All login failures use the same response. The frontend keeps account display data in React state, never the credential.

Unsafe requests require the CSRF header. Credentialed CORS is restricted to the configured frontend origin (`http://localhost:5173` locally). Set `COOKIE_SECURE=true` behind HTTPS in production; it defaults to false for local HTTP development.

Registration is limited to 5 attempts per client address per hour, and login to 10 attempts per 15 minutes. The limiter is in-memory and per application instance; multi-instance deployments should use a shared limiter. Forwarded client IP headers are not trusted by default.

Customer password recovery uses an email code. The reset endpoint gives a generic response to avoid revealing whether an email belongs to a customer; a successful reset revokes all sessions. Email OTP delivery requires a configured SMTP support mailbox; see [`EMAIL_SETUP.md`](EMAIL_SETUP.md). No administrator account is seeded or creatable through public registration, and the customer recovery flow cannot reset administrator passwords.

## Local verification

Backend integration tests use an isolated in-memory H2 database (`test` profile); they do not connect to MySQL. See `Backend/src/test/java/com/digicart/auth/AuthenticationFlowTest.java`.
