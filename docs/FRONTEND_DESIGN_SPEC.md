# DIGICART – FINAL UI/UX DESIGN SYSTEM, BRAND IDENTITY AND FRONTEND DEVELOPMENT SPECIFICATION

## 1. Project Overview

Build DigiCart as a premium men's fashion and accessories e-commerce platform specializing exclusively in:

1. Men's Footwear.
2. Men's Watches.

DigiCart is not a general-purpose multi-category marketplace.

The entire customer-facing experience must be designed around men's footwear and men's watches.

The objective is to create a professional, premium, modern and commercially viable e-commerce website that provides an excellent shopping experience.

Take design inspiration from:

- AJIO – fashion-oriented layouts and product discovery.
- Myntra – shopping navigation, filtering and product grids.
- Nike – footwear presentation and product photography.
- Fossil – premium watch presentation.
- Amazon – search, cart and shopping functionality.

Use these platforms as design references. Do not directly copy their branding or interfaces.

Create an independent DigiCart brand identity.

## 2. Brand Identity

Establish DigiCart as a premium men's lifestyle shopping brand.

Brand characteristics:

- Premium.
- Modern.
- Masculine.
- Sophisticated.
- Trustworthy.
- Fashion-oriented.
- User-friendly.

The website must not look like a generic e-commerce template.

Maintain a consistent brand identity across the homepage, product pages, authentication pages, cart, checkout and other customer-facing sections.

## 3. Official Colour Palette – Option A

Use the following colour palette as the official DigiCart brand colour system.

### 3.1 Primary Colours

| Colour | HEX | Purpose |
|---|---|---|
| Midnight Navy | #17243A | Primary brand colour |
| Deep Navy | #26364D | Secondary brand colour |
| Copper | #C08A57 | Premium accent colour |
| Champagne | #F5F1E9 | Warm background and highlight surfaces |
| White | #FFFFFF | Main content surfaces |
| Charcoal | #252525 | Primary text |

### 3.2 Colour Usage

Midnight Navy:
- Primary brand identity.
- Logo elements.
- Primary buttons where appropriate.
- Important navigation elements.
- Selected interactive states.

Deep Navy:
- Secondary buttons.
- Navigation hover states.
- Supporting brand elements.

Copper:
- Premium accent elements.
- Special promotional highlights.
- Selected decorative elements.
- Subtle emphasis.

Champagne:
- Promotional sections.
- Selected background sections.
- Premium editorial banners.

White:
- Main website background.
- Product cards.
- Forms and content surfaces.

Charcoal:
- Headings.
- Product names.
- Main text.

### 3.3 Additional Functional Colours

Use consistent semantic colours:

- Success: #16A34A
- Error: #DC2626
- Warning: #F59E0B
- Information: #2563EB
- Border: #E5E7EB
- Secondary text: #6B7280

Do not use copper as the primary colour for every button or interactive element.

Maintain appropriate colour contrast and readability.

### 3.4 Colour Consistency

Create centralized design tokens for all colours.

Do not hardcode different shades of the same colour throughout individual components.

All components must use the centralized DigiCart design tokens.

## 4. Theme Strategy

Use a light theme as the default and primary DigiCart experience.

Requirements:

- White and champagne-based surfaces.
- Midnight navy branding.
- Copper accents.
- Clean product presentation.
- Consistent text contrast.

Do not implement dark mode as a mandatory initial feature.

Keep the design architecture flexible enough to support a dark theme in the future.

Promotional banners may use different photography and background treatments, but they must remain consistent with the overall DigiCart brand identity.

## 5. Typography

Use professional, modern typography.

Recommended approach:

- Use a clean sans-serif font for the overall application.
- Use strong, readable headings.
- Maintain a consistent typography hierarchy.
- Give product names and prices clear visual importance.
- Use elegant editorial typography for promotional sections where appropriate.

Ensure typography remains readable on desktop and mobile devices.

## 6. Visual Design Direction

Build a premium men's lifestyle shopping experience.

Use:

- High-quality footwear photography.
- High-quality watch photography.
- Professional product grids.
- Clean white backgrounds.
- Champagne promotional sections.
- Midnight navy branding.
- Subtle copper accents.
- Consistent spacing.
- Carefully designed product cards.
- Professional navigation.

Avoid:

- Excessive gradients.
- Excessive shadows.
- Unnecessary animations.
- Too many colours.
- Cluttered layouts.
- Oversized decorative elements.
- Inconsistent component styles.

The design must prioritize products and shopping usability.

## 7. Homepage Design

Implement the homepage at:

`/DigiCart/home`

The homepage must be designed specifically for men's footwear and watches.

Recommended section order:

1. Promotional announcement bar.
2. Main header with DigiCart branding.
3. Main navigation.
4. Hero promotional banner.
5. Shop Men's Footwear.
6. Shop Men's Watches.
7. Trending Footwear.
8. Featured Watches.
9. Best Sellers.
10. New Arrivals.
11. Exclusive Offers.
12. Brand Showcase, if multiple brands are available.
13. Footer.

### Hero Section

Create a premium promotional hero section.

Use professional men's footwear or watch photography.

Include:

- Strong headline.
- Supporting description.
- Relevant promotional content.
- Clear shopping CTA.
- Appropriate responsive image treatment.

The hero section must communicate DigiCart's identity immediately.

### Category Sections

Create visually distinct sections for:

- Men's Footwear.
- Men's Watches.

Use category images and clear navigation.

Do not introduce unrelated product categories.

### Product Sections

Display actual products retrieved from backend APIs.

Do not hardcode production product data.

If a section has no available products, handle it gracefully.

## 8. Navigation Structure

Implement the following navigation:

- Home
- Men's Footwear
- Men's Watches
- New Arrivals
- Best Sellers
- Offers

### Men's Footwear Subcategories

Support categories such as:

- Sneakers.
- Casual Shoes.
- Formal Shoes.
- Sports Shoes.
- Sandals.
- Boots.

### Men's Watches Subcategories

Support categories such as:

- Analog Watches.
- Digital Watches.
- Chronograph Watches.
- Smart Watches, if included in the actual catalogue.

Load categories dynamically from the backend.

Do not assume every listed subcategory must contain products.

## 9. Product Listing Pages

Create professional product listing pages for footwear and watches.

Include:

- Product grid.
- Category filters.
- Brand filters, where applicable.
- Price range filters.
- Discount filters.
- Rating filters.
- Availability filters.
- Sorting.
- Pagination.

### Footwear-Specific Filters

Include:

- Shoe size.
- Colour.
- Brand.
- Style.
- Price.
- Availability.

### Watch-Specific Filters

Include:

- Watch type.
- Brand.
- Movement type.
- Strap material.
- Dial colour.
- Price.
- Availability.

Only display filters relevant to the selected product category.

## 10. Product Cards

Every product card must display:

- Product image.
- Product name.
- Brand, where applicable.
- Selling price.
- Original price, where applicable.
- Discount percentage, where applicable.
- Customer rating, where available.
- Wishlist action, when implemented.
- Availability information.
- Add to Cart action.

Use consistent image ratios and card dimensions.

Implement subtle hover effects and smooth transitions.

Maintain high-quality product presentation.

## 11. Product Details Pages

### Footwear Product Details

Include:

- Product image gallery.
- Product name.
- Brand.
- Price.
- Discount.
- Available sizes.
- Available colours, where applicable.
- Size selection.
- Stock availability.
- Quantity selector.
- Add to Cart.
- Product description.
- Specifications.
- Customer reviews, when implemented.

Prevent customers from selecting unavailable sizes or quantities exceeding stock.

### Watch Product Details

Include:

- Product image gallery.
- Product name.
- Brand.
- Price.
- Discount.
- Watch type.
- Movement type.
- Strap material.
- Dial size, where available.
- Water resistance, where available.
- Available colours or variants.
- Stock availability.
- Quantity selector.
- Add to Cart.
- Product description.
- Technical specifications.
- Customer reviews, when implemented.

Do not display technical attributes that are unavailable for a product.

## 12. Search Experience

Implement a professional search experience.

Requirements:

- Search by product name.
- Search by brand.
- Search by category.
- Search autocomplete.
- Search suggestions.
- Recent searches, where appropriate.
- Search result pages.
- No-results interface.

Support relevant product searches across both footwear and watches.

## 13. Cart and Checkout

Maintain the existing cart service requirements.

Implement:

- Cart product listing.
- Product image.
- Product name.
- Selected size or variant, where applicable.
- Unit price.
- Quantity controls.
- Remove item.
- Subtotal.
- Shipping charges.
- Total amount.
- Continue Shopping.
- Proceed to Checkout.

Provide a mini-cart drawer where appropriate.

Keep cart information synchronized with backend data.

Build a clean, trustworthy checkout experience.

Do not introduce fake payment functionality.

## 14. Authentication and Customer Pages

Preserve the established authentication architecture and route conventions.

Customer-facing routes must remain under:

`/DigiCart/...`

Examples:

- `/DigiCart/home`
- `/DigiCart/login`
- `/DigiCart/register`
- `/DigiCart/cart`

Implement additional customer pages as required by the existing architecture:

- Profile.
- Address Management.
- Wishlist.
- Checkout.
- Orders.
- Order Details.
- Order Tracking.

Use consistent DigiCart branding throughout.

## 15. Admin Interface

Keep the admin application separate from the customer-facing experience.

Admin route convention:

`/admin`

Implement a professional dashboard.

Include:

- Dashboard overview.
- Product management.
- Category management.
- Brand management, if required.
- Inventory management.
- Order management.
- Customer management.
- Reports and analytics.

The admin product management system must support the different attributes required by footwear and watches.

Preserve existing admin authentication and authorization requirements.

## 16. Frontend Technology Stack

Preserve the existing approved React + Vite frontend architecture.

Use the following technologies where compatible:

- React.
- Vite.
- TypeScript.
- Tailwind CSS.
- shadcn/ui.
- Motion for animations.
- Lucide React.
- React Router.
- TanStack Query.
- Zustand.
- React Hook Form.
- Zod.

Do not replace existing approved technologies without a justified architectural reason.

Avoid unnecessary dependencies.

## 17. Animation Standards

Use balanced, smooth animations.

Implement subtle animations for:

- Button interactions.
- Product cards.
- Navigation.
- Dropdowns.
- Mini-cart.
- Modals.
- Toast notifications.
- Loading transitions.

Avoid excessive motion and unnecessary visual effects.

Respect reduced-motion preferences.

Animations must not negatively affect performance.

## 18. Responsive Design

Support:

- Desktop.
- Laptop.
- Tablet.
- Mobile.

Ensure:

- Responsive navigation.
- Adaptive product grids.
- Proper image scaling.
- Mobile-friendly search.
- Accessible product filters.
- Responsive product details.
- Responsive cart and checkout.

Do not allow horizontal overflow.

Maintain consistent branding across all screen sizes.

## 19. Performance, Accessibility and SEO

Implement:

- Route-based lazy loading.
- Image optimization.
- Appropriate caching.
- Efficient API fetching.
- Reduced unnecessary re-renders.
- Semantic HTML.
- Keyboard navigation.
- Accessible labels.
- Visible focus indicators.
- Appropriate contrast.
- Image alternative text.
- Page titles and descriptions.
- Product metadata where appropriate.

Optimize public shopping pages for search engine discovery.

Prevent private customer and admin pages from being unnecessarily indexed.

## 20. Frontend Quality Acceptance Criteria

The frontend must meet the following standards before completion:

1. Consistent DigiCart brand identity.
2. Correct use of the official colour palette.
3. Premium visual presentation.
4. Professional product photography.
5. Functional navigation.
6. Functional search.
7. Functional filtering and sorting.
8. Working cart interactions.
9. Correct category-specific product details.
10. Proper backend integration.
11. Responsive layouts.
12. Loading, empty and error states.
13. Accessibility basics.
14. Performance optimization.
15. No major console errors.
16. No broken images.
17. No non-functional buttons.
18. No production dependency on hardcoded sample data.

Do not mark a frontend feature complete simply because its UI has been created.

Verify actual functionality.

## 21. Implementation Instructions

Implement the frontend progressively alongside the existing backend development phases.

For each relevant service:

1. Identify its frontend requirements.
2. Design its page layout.
3. Reuse the established DigiCart design system.
4. Implement reusable components.
5. Connect the appropriate backend APIs.
6. Implement all required interactions.
7. Verify functionality.
8. Verify responsive behavior.
9. Verify visual consistency.
10. Mark the feature complete only after verification.

Do not create a separate visual identity for each page.

Maintain a consistent DigiCart experience throughout the application.

## 22. Critical Architecture Preservation Rules

This UI/UX specification updates the business-specific frontend and design requirements.

Do not unnecessarily rewrite or replace existing architecture decisions.

Preserve:

- Existing backend technology stack.
- Existing database architecture.
- Existing authentication architecture.
- Existing JWT implementation.
- Existing API conventions.
- Existing route conventions.
- Existing service boundaries.
- Existing cart business rules.
- Existing project phase structure.

Update the product scope from a general multi-category marketplace to a specialized men's footwear and watches store.

Ensure all affected product, category, database, admin and frontend requirements remain consistent with this business scope.

The final DigiCart application must deliver a premium, modern, trustworthy and user-friendly shopping experience focused exclusively on men's footwear and men's watches.