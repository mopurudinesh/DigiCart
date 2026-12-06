# Verification and handover

Run local verification from PowerShell. In this Windows setup use `npm.cmd` to avoid PowerShell's `npm.ps1` execution-policy block.

## Automated checks

```powershell
# Frontend
cd C:\DigiCart\Frontend
npm.cmd run lint
npm.cmd test
npm.cmd run build

# Backend (from another terminal or after returning to the project root)
cd C:\DigiCart\Backend
mvn -o test
```

The backend tests use the isolated `test` profile and H2; they do not migrate or modify MySQL. The local MySQL-backed profile is `database` and applies Flyway migrations before Hibernate validates the schema.

## Local smoke check

1. Confirm MySQL `MySQL84` is running and `Backend/.env.local.properties` exists locally.
2. Start backend in one PowerShell window:

   ```powershell
   cd C:\DigiCart\Backend
   $env:SPRING_PROFILES_ACTIVE = 'database'
   mvn -o spring-boot:run
   ```

3. Start frontend in a second PowerShell window:

   ```powershell
   cd C:\DigiCart\Frontend
   npm.cmd run dev -- --host 127.0.0.1 --strictPort --bypass-lock
   ```

4. Check `http://localhost:8080/api/health`, open `http://localhost:5173/`, and sign in at `/login`. Admin sign-in is `/admin/login` for an already provisioned ADMIN. Keep both windows open; backend exceptions are printed in the backend window.
5. For payment behavior use Razorpay Test Mode only and follow [`CHECKOUT.md`](CHECKOUT.md).

## Recorded Phase 9 verification

Latest push-readiness verification (2026-12-06): backend `mvn test` and `mvn package` pass with 30 tests; frontend `npm test` passes all 9 tests and `npm run build` succeeds. `npm run lint` exits successfully with React advisory warnings. These checks do not verify a live MySQL deployment, email delivery, a Razorpay transaction, hosting, HTTPS, or accessibility acceptance. A local MySQL-backed startup previously validated through Flyway V27; V28 is present in source and will run as a pending migration on database-profile startup.

## Handover limits

The identity and name DigiCart are temporary. Verify the current catalog, prices, stock, descriptions, and photos before accepting real orders. Local startup, test-mode payment, admin provisioning, API routes, and database migration status are documented in the linked guides. Production hosting and production payment enablement are not complete.
