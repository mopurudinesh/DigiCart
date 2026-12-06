# Phase 7: Customer Orders

Order history is customer-only. All endpoints require a valid signed-in customer session. The API derives the customer ID from that session; it never accepts a customer ID from the browser.

## API

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/orders?page=0&size=10` | Return the signed-in customer's successful orders, newest paid first |
| `GET` | `/api/orders/{orderId}` | Return one successful order owned by the signed-in customer |

The list defaults to 10 orders per page and accepts page sizes from 1 through 50. Its response includes the order summaries, their saved line items, item count, total items/pages and whether another page exists. Pending, failed and cancelled checkouts are not purchase history. An order that does not exist, is not successful, or belongs to another customer returns the same `ORDER_NOT_FOUND` response.

Order and line-item details use the immutable values saved at checkout: product name, description, category, image, selected variant/options, quantity, unit price and line total. They do not recalculate against the current catalog. The payment summary preserves the saved subtotal, ₹0 delivery charge, ₹5 platform fee, GST (0.8% of product subtotal only), currency and total. Product reviews use the same successful order snapshots to calculate the server-owned `verifiedPurchase` flag; the storefront only shows the badge when the reviewed product appears in a successful order.

## Storefront

- `/orders` shows the customer's successful orders with pagination and an empty state.
- `/orders/{orderId}` shows a saved order receipt and item/bill breakdown.
- The signed-in profile menu links to **My orders**.
- Payment confirmation offers a direct link to the saved order details.

## Storage and verification

Phase 7 reuses the orders and order-items tables created earlier; it adds no schema migration. Verify with `cd Backend; mvn -o test` and `cd Frontend; npm.cmd run lint; npm.cmd test; npm.cmd run build`.
