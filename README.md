# FarmerConsumerMarketplace — Order Management & Recurring Delivery (Dipak)

Implements **Squad 4 — Dipak** of the Farmer-to-Consumer Marketplace blueprint: one-time orders,
recurring (daily / weekly / every-N-days) deliveries, farmer order views, status updates, cancellation
and tracking. Java 21, Spring Boot 3.5.x, MySQL, Spring Data JPA.

## Project layout (13 Java files)
```
com.cdac
├── FarmerConsumerMarketplaceApplication
└── order
    ├── entity       Order, OrderItem, RecurringOrder      (enums are nested inside them)
    ├── repository   OrderRepository, RecurringOrderRepository
    ├── dto          OrderDtos                             (all request/response records)
    ├── service      OrderService, RecurringOrderService,
    │                OrderGateway                          (link to Ritesh's / Nishant's modules)
    ├── scheduler    RecurringOrderScheduler
    └── controller   OrderController, RecurringOrderController
```

## Run
1. Create the MySQL database: `CREATE DATABASE farm_marketplace;`
   (If you ran the *old* starter before, drop and recreate it — table/column names changed.)
2. Set environment variables:
   ```bash
   export DB_URL='jdbc:mysql://localhost:3306/farm_marketplace'
   export DB_USERNAME='root'
   export DB_PASSWORD='your-local-mysql-password'
   ```
3. Run `FarmerConsumerMarketplaceApplication` (STS: *Import → Existing Maven Project*).

The app starts with `spring.profiles.active=standalone`, which uses a built-in demo product/address
source (`OrderGateway.DemoGateway`): every product has 100 units at 50.00; odd product ids belong to
farmer 1, even ids to farmer 2. This lets you test everything without the other modules.

## Temporary identity (until JWT is merged)
Send these headers; replace them with the authenticated user after Nishant's JWT module is merged:

| Header | Meaning |
|---|---|
| `X-User-Id` | the logged-in consumer |
| `X-Farmer-Id` | the logged-in farmer profile |

Ownership is enforced already: a consumer sees only their own orders/plans, a farmer only their own items.

## Endpoints

### `/orders`
| Method | Endpoint | Header | Purpose |
|---|---|---|---|
| POST | `/orders` | X-User-Id | Place order |
| GET | `/orders/my-orders` | X-User-Id | Consumer order history |
| GET | `/orders/{id}` | X-User-Id | Order details |
| GET | `/orders/farmer` | X-Farmer-Id | Farmer's incoming orders (own items only) |
| GET | `/orders/farmer/{id}` | X-Farmer-Id | One order, farmer's view |
| PATCH | `/orders/{id}/status` | X-Farmer-Id | Move to next status |
| PUT | `/orders/{id}/cancel` | X-User-Id **or** X-Farmer-Id | Cancel (PLACED / CONFIRMED only), releases stock |
| GET | `/orders/{id}/tracking` | X-User-Id | Tracking message |

Status flow: `PLACED → CONFIRMED → PROCESSING → SHIPPED → DELIVERED` (home delivery) or
`PROCESSING → READY_FOR_PICKUP → DELIVERED` (farm pickup). Cancelling uses the cancel endpoint.

### `/recurring-orders`
| Method | Endpoint | Header | Purpose |
|---|---|---|---|
| POST | `/recurring-orders` | X-User-Id | Create plan |
| GET | `/recurring-orders/my` | X-User-Id | My plans |
| GET | `/recurring-orders/{id}` | X-User-Id | Plan details |
| PATCH | `/recurring-orders/{id}` | X-User-Id | Update quantity, frequency, intervalDays, nextOrderDate, endDate, address, delivery/payment |
| PATCH | `/recurring-orders/{id}/pause` | X-User-Id | Pause |
| PATCH | `/recurring-orders/{id}/resume` | X-User-Id | Resume (missed days are not back-filled) |
| POST | `/recurring-orders/{id}/skip-next` | X-User-Id | Skip next delivery |
| DELETE | `/recurring-orders/{id}` | X-User-Id | Cancel plan |
| GET | `/recurring-orders/farmer/upcoming?days=7` | X-Farmer-Id | Upcoming demand for the farmer's products |

## Sample requests
Place an order (prices/totals/farmer are **never** sent — the backend looks them up):
```json
POST /orders          X-User-Id: 1
{
  "addressId": 5,
  "deliveryType": "HOME_DELIVERY",
  "paymentMethod": "COD",
  "items": [ { "productId": 101, "quantity": 2 }, { "productId": 105, "quantity": 1.5 } ]
}
```
Daily milk delivery:
```json
POST /recurring-orders     X-User-Id: 1
{
  "productId": 205, "quantity": 1, "frequency": "DAILY",
  "startDate": "2026-12-16", "endDate": null,
  "deliveryType": "HOME_DELIVERY", "paymentMethod": "COD", "addressId": 5
}
```
Every 2 days: `"frequency": "EVERY_N_DAYS", "intervalDays": 2`.
Update status: `PATCH /orders/1/status` with `X-Farmer-Id: 1` and `{ "status": "CONFIRMED" }`.

## How recurring delivery works
`RecurringOrderScheduler` runs daily at 02:00 (`marketplace.recurring.cron`). For each due ACTIVE plan,
in its own transaction, it checks there is no order yet for (plan, date), reserves stock, creates a normal
`Order` + `OrderItem` linked to the plan (`recurringOrderId`, `scheduledFor`), and moves `nextOrderDate`.
A DB unique constraint on `(recurring_order_id, scheduled_for)` is a second safety net.
If a product is inactive or out of stock, **no order is created**; the reason is saved in
`lastFailureReason` on the plan and the plan moves to its next date. The plan becomes `COMPLETED`
after `endDate`.

## Integration checklist (what other team members plug in)
1. **Ritesh / Nishant** — implement `OrderGateway` (4 methods: `getProduct`, `reserveStock`, `releaseStock`,
   `getAddressSnapshot`) as a Spring `@Service`, then **delete the line `spring.profiles.active=standalone`**
   from `application.properties` (and the `DemoGateway` class) so only one implementation exists.
   Contract: throw `IllegalArgumentException` (not found) / `IllegalStateException` (inactive, unapproved
   farmer, insufficient stock). Keep it in the caller's transaction so a failed order rolls back its reservation.
2. **Nishant** — replace the `X-User-Id` / `X-Farmer-Id` headers in the two controllers with the JWT principal;
   change `consumerId`, `productId`, `farmerId` columns to `@ManyToOne` (marked `TODO(integration)`).
3. **Khushi** — payment fills `Order.paymentStatus` (starts `PENDING`); shipment can read `Order`.
4. Shared `GlobalExceptionHandler` (integration lead) — this module already throws `ResponseStatusException`
   with proper 400 / 403 / 404 / 409 codes.

## Configuration
| Property | Default | Meaning |
|---|---|---|
| `marketplace.delivery-charge` | `0.00` | Flat charge added to HOME_DELIVERY orders |
| `marketplace.recurring.cron` | `0 0 2 * * *` | When the recurring job runs |
