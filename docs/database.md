# Booking data model

[Back to Roamly](../README.md) · [Schema SQL](../docker/schema.sql) · [Retry table](../src/main/resources/checkout-requests.sql) · [Sample data](../src/main/resources/local-data.sql)

A completed purchase is a row in `carts` with status `ordered`. Each destination has a `cart_items` row. The party size applies to the entire order, including all selected excursions.

```mermaid
erDiagram
    countries ||--o{ divisions : contains
    divisions o|--o{ customers : groups
    customers o|--o{ carts : places
    carts ||--o{ cart_items : contains
    vacations o|--o{ cart_items : selects
    vacations o|--o{ excursions : offers
    cart_items ||--o{ excursion_cartitem : includes
    excursions ||--o{ excursion_cartitem : links
    carts {
        bigint cart_id PK
        bigint customer_id FK
        int party_size
        decimal package_price
        string status
        string order_tracking_number
    }
    cart_items {
        bigint cart_item_id PK
        bigint cart_id FK
        bigint vacation_id FK
    }
    excursion_cartitem {
        bigint cart_item_id PK, FK
        bigint excursion_id PK, FK
    }
    checkout_requests {
        string key_hash PK
        string request_hash
        string tracking_number
    }
```

The diagram follows MySQL's nullable foreign keys. Checkout enforces additional rules such as requiring an existing customer, at least one vacation and a match between each excursion and its vacation.

## How a retry finds the order

`checkout_requests` stores a SHA-256 hash of the key as its primary key, a hash of the submitted body and the resulting tracking number. The tracking number links the records logically. The schema does not declare a foreign key between these tables.

The key reservation, order insert and tracking number update commit together. If validation fails, the transaction rolls back and the key remains available. The API stores no automatic expiry date for keys.

## Inspect a customer's bookings

This query returns one row per order. Counting distinct cart items avoids counting a destination more than once when it has several excursions.

```sql
SELECT c.order_tracking_number, c.create_date, c.status,
       c.party_size, c.package_price,
       COUNT(DISTINCT i.cart_item_id) AS destinations,
       COUNT(e.excursion_id) AS selected_excursions
FROM carts c
JOIN cart_items i ON i.cart_id = c.cart_id
LEFT JOIN excursion_cartitem e ON e.cart_item_id = i.cart_item_id
WHERE c.customer_id = 1
GROUP BY c.cart_id, c.order_tracking_number, c.create_date,
         c.status, c.party_size, c.package_price
ORDER BY c.create_date DESC;
```

The receipt retains the original total even if catalog prices change. Individual fare breakdowns and destination names are not snapshotted at checkout.
