# Phase 6: Payment and Checkout

Checkout is a customer-only flow. The backend reads the signed-in customer's cart, recalculates every charge, creates an immutable order snapshot, reserves stock, and creates a Razorpay order. Browser values are never used as the source of price, tax, fees, quantity, or payment success.

## Charges and snapshot

The order stores product subtotal, ₹0 delivery charge, ₹5 platform fee, and GST at 0.8% of product subtotal only (excluding delivery and platform fee), rounded half up to paise. The total is subtotal + platform fee + GST. Razorpay receives that complete amount in paise. Each line keeps product name, description, category, image, selected variant/options, quantity, unit price, and line total as they were at checkout.

## API

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/payment/create` | Create or resume the customer's pending checkout; requires an `Idempotency-Key` UUID header |
| `POST` | `/api/payment/verify` | Verify signature and confirm the provider's captured payment against the saved order |
| `GET` | `/api/payment/pending` | List the customer's checkouts that still need a final payment result |
| `POST` | `/api/payment/return` | Reconcile pending checkouts when a customer returns to the cart; close unpaid ones automatically |
| `POST` | `/api/payment/{orderId}/reconcile` | Check Razorpay for a captured payment after a browser interruption |
| `POST` | `/api/payment/{orderId}/cancel` | Reconcile first, then cancel an unpaid checkout and release its stock reservation |

Verification checks order ownership, stored Razorpay order ID, checkout signature, payment ID, amount, INR currency, and provider captured status. Only a captured payment clears the purchased quantities from the cart. If cart quantities changed after checkout started, only the purchased quantity is removed. When the customer returns to the cart, pending checkouts are checked with Razorpay: captured payments are completed, unpaid checkouts are closed and their stock is released, and any unresolved payment stays pending. Cancelled checkout records are retained internally for payment reconciliation but do not appear in the customer's pending list. A checkout whose total differs from the current cart can be cancelled after closing any open Razorpay window, then restarted at the current server-calculated total.

## Local Razorpay Test Mode setup

1. In the Razorpay dashboard, switch to **Test Mode** and create API keys.
2. Copy the Key ID and Key Secret into `Backend/.env.local.properties` using these names:

   ```properties
   RAZORPAY_KEY_ID=rzp_test_your_key_id
   RAZORPAY_KEY_SECRET=your_test_key_secret
   ```

3. Keep that file local and private. Never put the Key Secret in frontend files, source control, screenshots, or chat.
4. Restart the backend and complete a payment from the DigiCart checkout dialog. For a successful UPI test, enter `success@razorpay`; use `failure@razorpay` to exercise a declined payment. Razorpay's Test Mode simulates payment without deducting real money. See the [Razorpay Test Mode checkout instructions](https://hdfcbank-collectnow-docs.razorpay.com/payments/server-integration/python/integration-steps/) for additional payment methods and test details.

The backend rejects non-test Key IDs. The browser receives only the public Key ID. A successful end-to-end Test Mode payment is required to pass the Phase 6 completion gate; this workspace passed that gate on 2026-11-30, with the saved order and cart verified in MySQL.

## Verification

- Backend: `cd Backend; mvn -o test`
- Frontend: `cd Frontend; npm run lint; npm test; npm run build`
- Database: the `database` profile applies Flyway V13 and Hibernate validates the mapped order and payment columns.

See [`ORDERS.md`](ORDERS.md) for the Phase 7 customer order-history API, pages and ownership behavior.
