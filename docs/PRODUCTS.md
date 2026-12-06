# Product Details, Ratings and Reviews

Product cards open `/product/:productId` from the image or product name. The detail page shows the product description, image gallery, price, current stock, average rating, review count and add-to-cart controls.

## Sizes, colours and other options

Admins define option dimensions and values per product in the protected admin workspace. Footwear creation suggests UK 6–11 sizes and colour; watch creation suggests dial colour, strap colour and strap material. These are editable suggestions, not hardcoded limitations. Admins can use other dimensions such as watch case size or movement and assign stock to each generated combination. Each combination can also have a price, image, and description override. Selecting compatible options on the product detail page updates its option label, selected image, description, price and availability. The selected variant is required when adding an optioned product to cart.

Variant stock is checked and reserved independently, then released during checkout recovery where appropriate. The selected option values, label, price and product details are saved with the order, so later catalog edits do not rewrite order history. For the admin setup, see [`ADMIN.md`](ADMIN.md).

## API

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `GET` | `/api/products/{id}` | Public | Product detail and rating summary |
| `GET` | `/api/products/{id}/reviews?page=0&size=10` | Public | Paginated, visible customer reviews and average rating |
| `GET` | `/api/products/{id}/reviews/mine` | CUSTOMER | Read the signed-in customer's review; `204` if none |
| `POST` | `/api/products/{id}/reviews` | CUSTOMER | Create a review |
| `PUT` | `/api/products/{id}/reviews/mine` | CUSTOMER | Edit the signed-in customer's review |

Review bodies contain a rating from 1 through 5 and review text from 5 through 2,000 characters. The database enforces one review per customer and product, and the backend validates all input. Reviewer display names show the first name and last initial only.

Product detail and review reads are public. Creating or editing a review requires a signed-in customer and CSRF protection. There are no fabricated or seeded reviews; a new product displays “No reviews yet.”

The catalog also supports optional `brand`, `originalPrice`, average rating and variant option facets. The listing endpoint accepts `q`, `minPrice`, `maxPrice`, `inStock`, `brand`, `offers`, `minRating`, `minDiscount`, and `optionName`/`optionValue` filters. Offers are based on an admin-entered original price greater than the current price. `GET /api/products/best-sellers?limit=8` ranks paid order-item sales; it returns no invented best sellers before paid sales exist.

Public review responses include a `verifiedPurchase` flag. It is true only when the reviewer's successful order history contains the product; pending, failed and cancelled checkouts do not count. The storefront displays a **Verified purchase** badge only when that server-calculated flag is true. The customer cannot set the flag. No demo ratings or review text are seeded; the preview catalog starts with no reviews.
