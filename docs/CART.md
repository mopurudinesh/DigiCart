# Cart Management

Phase 5 implements persistent carts for signed-in customers. Cart requests use the secure `authToken` cookie; JWTs are not sent in request bodies or browser storage. The backend derives the customer ID from the authenticated principal.

## Customer API

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/cart/add` | Add one unit or increment an existing cart line |
| `GET` | `/api/cart` | Read cart items and server-calculated charges |
| `GET` | `/api/cart/count` | Read total units for the header badge |
| `PUT` | `/api/cart/update` | Set quantity; zero removes the line |
| `DELETE` | `/api/cart/remove?productId=...` | Remove a product |

All endpoints require a CUSTOMER role. Request bodies accept product IDs and quantities only. Prices, fees, tax, user IDs and totals are not accepted from the browser.

## Price calculation

For a non-empty cart:

```text
subtotal       = sum(unit price × quantity)
platform fee   = ₹5.00
GST            = round-half-up(subtotal × 0.8%, 2 decimals)
delivery       = ₹0.00
grand total    = subtotal + platform fee + GST
```

Delivery is not charged. Platform fee is excluded from the GST base. An empty cart has zero subtotal, delivery, platform fee, GST and grand total. Values are calculated using Java `BigDecimal` and displayed in INR.

The configured local values are in `Backend/src/main/resources/application.yml`. Keep the browser display informational; the server remains authoritative.

## Stock and concurrency

- Adding an item checks that its product and category are active and stock is available.
- Quantity updates cannot exceed current stock. Setting quantity to zero removes the item.
- Cart items do not reserve stock. Phase 6 locks and validates products, then reserves stock for an order snapshot.
- Cart mutations take a pessimistic lock on the customer row. This serializes simultaneous mutations for one customer; the database unique constraint on `(user_id, product_id)` remains in place.
- Each customer's cart is isolated by the authenticated customer ID.

## Storefront

Product cards support Add to Cart. The customer cart badge reflects the server response after each mutation. `/cart` is protected by the customer route guard and shows product lines, quantity controls, removals, an order summary, loading/error states and an empty state. Its checkout button starts Razorpay Test Mode checkout, and a customer can recheck an unresolved payment without losing the cart.

## Verification

- Backend: `cd Backend; mvn -o test` (cart tests cover ownership, authentication, stock, amounts, removal, badge count and simultaneous additions).
- Frontend: `cd Frontend; npm run lint; npm test; npm run build`.
