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

## ScoopSmart Feature Module 34 - Add delivery performance tracking

- **Module:** `feature-modules/scoopsmart40/delivery-performance-tracker.js`
- **Purpose:** Calculate delivery performance from assigned and completed orders.
- **Required fields:** deliveryPersonId, completedOrders, delayedOrders, averageMinutes, period
- **Exports:** `createRecord`, `validateRecord`, `calculatePercentage`, and `FEATURE_INFO`.

This module is independently maintained and can be integrated into the relevant application workflow.
