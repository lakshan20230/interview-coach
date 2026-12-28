# Interview Coach Google Play subscriptions

Create these subscription products in Play Console under Monetize with Play → Products → Subscriptions.

| Product ID | Weekly base plan `weekly` | Monthly base plan `monthly` | Yearly base plan `yearly` |
| --- | ---: | ---: | ---: |
| `basic` | ₹49 | ₹149 | ₹1,299 |
| `standard` | ₹99 | ₹299 | ₹2,499 |
| `premium` | ₹199 | ₹599 | ₹4,999 |

Choose auto-renewing base plans, set the intended countries and prices, then activate them. Product and base plan IDs must match the app. Prices displayed by Play can vary by country and taxes.

The Android upgrade screen currently loads the available base-plan prices from Play. Checkout is intentionally unavailable until the Play subscription integration and backend access synchronization are complete. Existing Razorpay test plans cannot be used by Play Billing.

Before release, complete the Play payments profile and test the purchase, renewal, cancellation and access flows through a Play testing track. No Play Console products have been created by this change.
