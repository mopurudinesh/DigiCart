# Deploy DigiCart on Render and Aiven

This blueprint deploys the React storefront as a Render static site and the Spring Boot API as a Render web service. The API uses the existing Aiven MySQL service. The blueprint does not create a second Aiven service.

## Costs and demo limits

- The Render services are configured for the Free plan. The API can sleep while idle and take time to wake.
- The Aiven MySQL service currently uses the Developer plan. Aiven's console shows a $50 trial balance and a $5/month estimated cost after trial credits. The trial lasts 30 days; the service is powered off when the trial ends or credits run out unless billing is configured.
- Render Free has an ephemeral filesystem. Review media uploaded to the API can be lost when the service restarts or redeploys. Product images added by URL are not stored on the API.
- Render Free blocks outbound SMTP on ports 25, 465, and 587. Use an email provider SMTP endpoint on port 2525 if the provider supports it; otherwise OTP signup and password reset will fail until mail delivery is changed to an HTTPS API.

## Before creating services

1. In Aiven, keep the running `mysql-...` service. Copy its public hostname and port from the service Overview/Connection information. Render is configured for Singapore to match the Aiven service region.
2. In the Aiven MySQL SQL editor or a MySQL client, create an empty `digicart_db` schema and two separate accounts:
   - `digicart_migrator`: schema DDL and data privileges required by Flyway migrations.
   - `digicart_app`: `SELECT`, `INSERT`, `UPDATE`, and `DELETE` privileges on `digicart_db`.
3. Keep the generated database passwords private. Do not put them in GitHub, `render.yaml`, chat, or source files.
4. Verify the current GitHub `main` branch contains this deployment configuration.

## Render setup

1. In the Render `DigiCart` project, choose **New** → **Blueprint** and select the GitHub repository `mopurudinesh/DigiCart`, branch `main`, and root `render.yaml`.
2. The blueprint defines `digicart-api` (`https://digicart-api.onrender.com`) and `digicart` (`https://digicart.onrender.com`).
3. Set the API service's required environment values in Render's secret fields:
   - `DB_HOST`: Aiven public hostname (hostname only).
   - `DB_PORT`: Aiven public MySQL port (replace the default `3306` if Aiven shows another port).
   - `DB_NAME`: `digicart_db`.
   - `DB_USERNAME` / `DB_PASSWORD`: `digicart_app` account.
   - `DB_MIGRATOR_USERNAME` / `DB_MIGRATOR_PASSWORD`: migration account.
4. Let Render generate `JWT_SECRET`; never reuse local JWT secrets.
5. Set `MAIL_HOST`, `MAIL_USERNAME`, and `MAIL_PASSWORD` to the SMTP provider's credentials. The blueprint defaults to port 2525 and the DigiCart support sender; use a provider endpoint that supports STARTTLS on that port.
6. Set `DIGICART_ADMIN_BOOTSTRAP_EMAIL` and `DIGICART_ADMIN_BOOTSTRAP_PASSWORD` to the new admin login. Use a new, strong password; do not reuse a local or previously shared password.
7. Deploy the blueprint. The API runs Flyway migrations on first startup. Check `/api/health` before using the storefront.
8. If Render assigned different service URLs, update `FRONTEND_ORIGIN`, `VITE_API_BASE_URL`, and `VITE_ADMIN_BASE_URL` in Render, then redeploy the static site and API.

## First administrator

The database starts empty. The blueprint enables the one-time admin bootstrap. After startup confirms the administrator was created, set `DIGICART_ADMIN_BOOTSTRAP_ENABLED=false`, remove the bootstrap email and password variables, and redeploy.

## Before sharing the demo

- Configure HTTPS email delivery through a provider API; the current SMTP implementation cannot send from Render Free.
- Add durable object storage for customer review uploads, or treat review uploads as temporary demo data.
- Configure Razorpay test credentials if the payment flow is to be demonstrated. Use test-mode credentials only.
- Verify registration, login, product browsing, admin access, checkout test flow, and media behavior on the deployed URLs.
