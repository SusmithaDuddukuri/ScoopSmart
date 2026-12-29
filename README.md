# ScoopSmart
Needs JDK 17+ and Maven. Internet is needed for the first build and for photos.

    mvn spring-boot:run

Then open http://localhost:8080

Demo only: no payments; the contact form is not sent; tracking is time-based.

## Features
Menu search and filters, mood-based suggestions, cart, BCrypt sign-in, profile, notifications, order tracking.

## Structure
`controller` (HTTP), `service` (business rules), `repository` (JPA), `model`, `dto`, `exception`.

## API
| Method | Path | Sign-in |
|---|---|---|
| GET | /api/flavours | No |
| POST | /api/auth/register, /login, /logout | No |
| GET | /api/auth/me | Yes |
| POST | /api/orders | Yes |
| GET | /api/orders | Yes |
| GET, POST | /api/work/** | Staff, Delivery |
| GET | /api/owner/orders | Owner |
| GET, POST | /api/admin/** | Admin |

## Tests
`mvn test`

## Roles
| Role | Login | Password | Access |
|---|---|---|---|
| Customer | register yourself | | Own orders and tracking |
| Staff | staff@scoopsmart.test | Staff@123 | Prepare new orders |
| Delivery | delivery@scoopsmart.test | Delivery@123 | Pick up and deliver |
| Shop owner | owner@scoopsmart.test | Owner@123 | Sales report |
| Admin | admin@scoopsmart.test | Admin@123 | Users, roles, messages |

Set `app.demo-accounts=false` and use an empty database before real use.

Photos come from Wikimedia Commons; each preview links to its source.

## ScoopSmart Feature Module 1 - Add flavour catalog management

- **Module:** `feature-modules/scoopsmart40/flavour-catalog-manager.js`
- **Purpose:** Maintain ice-cream flavours with descriptions, categories, availability, and pricing.
- **Required fields:** flavourName, category, price, availability, description
## ScoopSmart Feature Module 2 - Add flavour ingredient registry

- **Module:** `feature-modules/scoopsmart40/flavour-ingredient-registry.js`
- **Purpose:** Track ingredient details and quantities associated with each ice-cream flavour.
- **Required fields:** flavourId, ingredientName, quantity, unit, isOptional
## ScoopSmart Feature Module 3 - Add allergen information management

- **Module:** `feature-modules/scoopsmart40/allergen-information-manager.js`
- **Purpose:** Record allergen information and dietary warnings for products.
- **Required fields:** productId, allergenName, severity, displayWarning
## ScoopSmart Feature Module 4 - Add topping customization

- **Module:** `feature-modules/scoopsmart40/topping-customization-manager.js`
- **Purpose:** Manage optional toppings and their additional charges.
- **Required fields:** toppingName, price, available, category
## ScoopSmart Feature Module 5 - Add cone and cup size selection

- **Module:** `feature-modules/scoopsmart40/cone-size-selector.js`
- **Purpose:** Maintain serving sizes and associated price adjustments.
- **Required fields:** sizeName, servingCapacity, priceAdjustment, available
## ScoopSmart Feature Module 6 - Add custom dessert builder

- **Module:** `feature-modules/scoopsmart40/custom-dessert-builder.js`
- **Purpose:** Create customized desserts from selectable flavours, toppings, and serving sizes.
- **Required fields:** customerId, flavourIds, toppingIds, servingSize, totalPrice
## ScoopSmart Feature Module 7 - Add seasonal flavour scheduling

- **Module:** `feature-modules/scoopsmart40/seasonal-flavour-scheduler.js`
- **Purpose:** Schedule limited-time flavours with activation and expiry dates.
- **Required fields:** flavourId, startDate, endDate, seasonName, active
## ScoopSmart Feature Module 8 - Add product review moderation

- **Module:** `feature-modules/scoopsmart40/product-review-moderator.js`
- **Purpose:** Track customer reviews and moderation decisions.
- **Required fields:** reviewId, productId, rating, status, moderatorId
## ScoopSmart Feature Module 9 - Add product recommendation rules

- **Module:** `feature-modules/scoopsmart40/product-recommendation-rules.js`
- **Purpose:** Store rules for recommending flavours based on customer preferences.
- **Required fields:** customerId, preferredCategory, preferredFlavours, recommendationLimit
## ScoopSmart Feature Module 10 - Add combo offer management

- **Module:** `feature-modules/scoopsmart40/combo-offer-manager.js`
- **Purpose:** Configure dessert combos with bundled products and discounted pricing.
- **Required fields:** offerName, productIds, discountPercentage, startDate, endDate
## ScoopSmart Feature Module 11 - Add inventory batch tracking

- **Module:** `feature-modules/scoopsmart40/stock-batch-tracker.js`
- **Purpose:** Track stock batches, quantities, received dates, and batch references.
- **Required fields:** productId, batchNumber, quantity, receivedDate, expiryDate
## ScoopSmart Feature Module 12 - Add ingredient stock monitoring

- **Module:** `feature-modules/scoopsmart40/ingredient-stock-monitor.js`
- **Purpose:** Monitor ingredient stock and minimum quantity thresholds.
- **Required fields:** ingredientName, availableQuantity, minimumQuantity, unit
## ScoopSmart Feature Module 13 - Add inventory reorder planning

- **Module:** `feature-modules/scoopsmart40/stock-reorder-planner.js`
- **Purpose:** Create reorder records when product or ingredient stock falls below thresholds.
- **Required fields:** itemId, currentStock, reorderLevel, reorderQuantity, supplierId
## ScoopSmart Feature Module 14 - Add stock wastage register

- **Module:** `feature-modules/scoopsmart40/stock-wastage-register.js`
- **Purpose:** Record spoiled, damaged, or expired inventory and associated losses.
- **Required fields:** itemId, quantity, wastageReason, recordedDate, estimatedLoss
## ScoopSmart Feature Module 15 - Add freezer temperature logging

- **Module:** `feature-modules/scoopsmart40/freezer-temperature-log.js`
- **Purpose:** Maintain freezer temperature readings and compliance observations.
- **Required fields:** freezerId, temperature, recordedAt, acceptableRange, remarks
- **Exports:** `createRecord`, `validateRecord`, `calculatePercentage`, and `FEATURE_INFO`.

This module is independently maintained and can be integrated into the relevant application workflow.

### Add customer flavour subscriptions

Manage recurring customer flavour subscriptions, preferences, quantities, and renewal dates.

- Module: `feature-modules/scoopsmart30b/customer-flavour-subscriptions.js`
- Export: `CustomerFlavourSubscriptions`
- Includes record creation, lookup, updates, deletion, filtering, and summary operations.
