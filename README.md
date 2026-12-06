# DigiCart

DigiCart is an e-commerce storefront and admin application for footwear and watches. The name and visual identity are temporary. The full requirements and technical architecture are in [ARCHITECTURE.md](ARCHITECTURE.md).

## Project layout

```text
Backend/   Java 17+ / Spring Boot REST API and backend configuration
Frontend/  JavaScript / React / Vite / Material UI storefront
```

Frontend features and dependencies stay in `Frontend/`; backend features and dependencies stay in `Backend/`. Shared project guidance and progress tracking stay at the root.

## Prerequisites

- Java 17 or later
- Maven 3.6.3 or later
- Node.js 20.19+ or 22.12+
- npm
- MySQL 8.x with the approved `digicart_db` schema

## Start the applications

Open two PowerShell windows. MySQL must be running and `Backend/.env.local.properties` must exist.

Backend window (MySQL must be running and `Backend/.env.local.properties` must exist):

```powershell
cd C:\DigiCart\Backend
$env:SPRING_PROFILES_ACTIVE = 'database'
mvn -o spring-boot:run
```

Frontend window:

```powershell
cd C:\DigiCart\Frontend
npm.cmd run dev -- --host 127.0.0.1 --strictPort --bypass-lock
```

When both windows show that their services are ready, open http://localhost:5173/login in your browser. Keep both PowerShell windows open while using DigiCart.

Local addresses:

- Frontend: http://localhost:5173
- Backend health endpoint: http://localhost:8080/api/health
- API documentation: http://localhost:8080/swagger-ui.html

Flyway migration source V1–V28 defines the database schema; local database contents are not included in Git. The optional SQL seed script is only for local preview products and is never run at application startup. Add categories and products through the admin panel for a fresh catalog. Customers can browse products and reviews, choose admin-configured product options, manage a server-priced cart, check out with Razorpay Test Mode, and view their completed orders. Review cards show a verified-purchase badge only when a matching successful order exists. Admin sign-in is at `/admin/login`; account provisioning steps are in [`docs/ADMIN.md`](docs/ADMIN.md). New customer signup requires email OTP verification, and customers can reset their passwords by email OTP; configure the support SMTP mailbox using [`docs/EMAIL_SETUP.md`](docs/EMAIL_SETUP.md). See [`docs/API.md`](docs/API.md) for routes, [`docs/SECURITY.md`](docs/SECURITY.md) for security behavior and deployment limitations, and [`docs/TESTING.md`](docs/TESTING.md) for verification commands. Feature references: [`docs/DATABASE.md`](docs/DATABASE.md), [`docs/AUTHENTICATION.md`](docs/AUTHENTICATION.md), [`docs/CART.md`](docs/CART.md), [`docs/CHECKOUT.md`](docs/CHECKOUT.md), [`docs/ORDERS.md`](docs/ORDERS.md), and [`docs/PRODUCTS.md`](docs/PRODUCTS.md).

## Verification commands

```powershell
# Frontend
cd Frontend
npm.cmd run lint
npm.cmd test
npm.cmd run build

# Backend
cd ..\Backend
mvn -o test
```

See [PROGRESS.md](PROGRESS.md) for phase status, verification evidence, and the project completion bar.
