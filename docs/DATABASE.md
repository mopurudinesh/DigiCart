# DigiCart database

## Local connection

- MySQL Server 8.4.13, service `MySQL84`, at `localhost:3306`.
- Schema: `digicart_db`, using `utf8mb4` and `utf8mb4_0900_ai_ci`.
- The `database` Spring profile reads `Backend/.env.local.properties`, which is ignored by Git. Keep its generated credentials and signing secret private.
- The application account `digicart_app` is data-only. Flyway uses the separate scoped `digicart_migrator` account. Normal app startup validates the schema (`ddl-auto: validate`); Flyway applies pending migrations and has `clean-disabled: true`.

## Schema status

Flyway versions V1–V28 are the project schema history. Migrations are in `Backend/src/main/resources/db/migration/` and run in order. A local MySQL 8.4.13 startup previously validated through V27; the current migration set is in source and Flyway applies pending migrations at database-profile startup. Never edit an already-applied migration; add a new versioned migration instead.

| Versions | Schema change |
|---|---|
| V1–V2 | Accounts, role, password hashes and hashed/revocable JWT records |
| V3–V4 | Catalog, images and customer cart |
| V5–V6 | Orders, immutable order-item snapshots and payment attempts |
| V7–V8 | Remove redundant catalog index; migrate account names from username to first/last name |
| V9–V10 | Category hierarchy, then focused Footwear and Watches departments |
| V11–V12 | Product reviews and rating-column type alignment |
| V13 | Checkout charge snapshots, stock reservation and payment recovery support |
| V14 | Administrator audit events |
| V15 | Product option variants, variant-aware cart lines and order snapshots |
| V16 | Hashed email OTP challenges for pending registration and customer password recovery |
| V17 | Perceptual hashes used to find visually similar catalog images |
| V18 | Customer-owned delivery addresses and wishlist entries |
| V19 | Immutable delivery-address snapshot on each order |
| V20 | Product brand and original price for brand discovery and genuine offer display |
| V21–V22 | Admin catalog management and category-specific product attributes |
| V23 | Inventory adjustment history |
| V24 | Order fulfillment operations |
| V25 | Admin refunds |
| V26 | Coupon promotions |
| V27 | Store preferences |
| V28 | Product video links and customer review media |

`Backend/scripts/seed-demo-catalog.sql` is an optional repeatable manual seed for local previews; application startup does not insert products. A newly migrated schema can be populated through the admin panel. Product, customer, order, payment, and review records are operational data. Do not drop or reset this schema to troubleshoot the app.

## Migration and verification

For normal use, start with `SPRING_PROFILES_ACTIVE=database`; Flyway migrates automatically with the migrator account before Hibernate validates mappings. For the one-time local account/bootstrap flow, see `Backend/scripts/migrate-database.cmd` and the comments in that script. Do not put the MySQL root password into tracked files or command history.

Read-only checks in MySQL Workbench or the MySQL CLI:

```sql
SELECT version, description, success
FROM digicart_db.flyway_schema_history
ORDER BY installed_rank;

SHOW TABLES FROM digicart_db;
```

The application should connect as `digicart_app`; do not use root as the runtime account. More details on local startup and security are in [`../README.md`](../README.md) and [`SECURITY.md`](SECURITY.md).
