# Offer Service

Manages promo codes, discount offers, free food, and free delivery offers.

## Offer Types
- `FLAT_DISCOUNT` — Fixed amount off (e.g., ₹50 off)
- `PERCENTAGE` — Percentage off with optional cap
- `FREE_FOOD` — Entire order free
- `FREE_DELIVERY` — Delivery fee waived

## Endpoints
- GET /api/v1/offers — List active offers
- POST /api/v1/offers — Create offer (ADMIN)
- POST /api/v1/offers/validate — Validate promo code
- POST /api/v1/offers/apply — Apply promo to order
