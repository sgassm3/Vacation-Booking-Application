# Roamly REST API

[Back to Roamly](../README.md) · [Database diagram](database.md) · [Setup](setup.md)

Use `http://127.0.0.1:8080/api` for H2 or `http://127.0.0.1:8081/api` for Docker. These endpoints are for local demos without authentication. Use fictional data only.

## Browse the catalog and booking history

Spring Data REST serves HAL JSON. Collection results appear under `_embedded`. Follow `_links` for related records. All paths below are relative to the API base.

| Method | Path | Result |
| --- | --- | --- |
| GET | `/vacations` | Catalog under `_embedded.vacations` |
| GET | `/vacations/{id}` | Title, description and fare |
| GET | `/vacations/{id}/excursions` | Available excursions |
| GET | `/customers` | Demo customers |
| GET | `/customers/{id}/carts` | Customer orders with tracking numbers and stored totals |
| GET | `/carts/{id}/cartItem` | Cart items for the order |
| GET | `/cartItems/{id}/vacation` | Selected destination |
| GET | `/cartItems/{id}/excursions` | Selected excursions |
| POST | `/checkout/purchase` | Validate and store an order |

## Try checkout

Send this JSON to `POST /api/checkout/purchase` with `Content-Type: application/json`.
The example books Sedona and its guided hike for one traveler using the local data.

```json
{
  "customer": { "id": 1 },
  "cart": { "party_size": 1, "package_price": 550.00 },
  "cartItems": [
    { "vacation": { "id": 1 }, "excursions": [{ "id": 1 }] }
  ]
}
```

Checkout requires an existing customer, a positive party size and package price,
and at least one vacation. Excursions are optional and must belong to the
selected vacation. Checkout adds the catalog prices of all vacations and selected
excursions, then multiplies by the party size. For example, two travelers
booking Sedona and the guided hike pay 2 × ($495 + $55) = $1,100.
The submitted `package_price` must match this total. A mismatch returns HTTP
400 and saves no order. Refresh the catalog and confirm the updated price
before submitting again. The vacation, excursion, cart and cart item
repository endpoints are read-only. Create orders through checkout.

Success returns HTTP 200 with an `orderTrackingNumber`. Change the excursion ID
to 2 to try an invalid booking. The API returns HTTP 400 with the reason in
`detail` and saves no order.

## Retry a checkout safely

Generate a UUID for each new booking and send it as the optional
`Idempotency-Key` header. After a timeout, resend the same key and exact JSON
body, including whitespace and field order. The API returns the original
tracking number even if two requests arrive together. Without this header,
each successful request creates an order.

Keys are case-sensitive, shared across customers, and accept 1–128 ASCII
letters, digits, hyphens or underscores. A changed body with a previously
successful key returns HTTP 409. A failed checkout leaves the key available.

The database stores hashes of the key and body alongside the tracking number
in the same transaction as the booking. Keys have no automatic expiration.
Restarting the local demo clears both orders and keys.

## Try a retry

With the local API running, paste this into PowerShell. It sends the same booking twice. The two travelers pay $1,100 in total for Sedona and the hike. Expect one order, one tracking number and `True`.

```powershell
$body = @'
{
  "customer": { "id": 1 },
  "cart": { "party_size": 2, "package_price": 1100.00 },
  "cartItems": [
    { "vacation": { "id": 1 }, "excursions": [{ "id": 1 }] }
  ]
}
'@
$request = @{
    Uri = 'http://127.0.0.1:8080/api/checkout/purchase'
    Method = 'Post'
    ContentType = 'application/json'
    Headers = @{ 'Idempotency-Key' = [guid]::NewGuid().ToString() }
    Body = $body
}
$first = Invoke-RestMethod @request
$retry = Invoke-RestMethod @request
$first.orderTrackingNumber
$first.orderTrackingNumber -eq $retry.orderTrackingNumber
```

Keep the same PowerShell session. Change the submitted price and resend the request under the original key. Expect HTTP 409 because the key already belongs to a different request.

```powershell
$request.Body = $body.Replace('1100.00', '1.00')
Invoke-RestMethod @request
```

Now try the altered price with a fresh key. Expect HTTP 400 because the submitted amount fails the catalog price check. Neither rejected request should create another order.

```powershell
$request.Headers['Idempotency-Key'] = [guid]::NewGuid().ToString()
Invoke-RestMethod @request
```
