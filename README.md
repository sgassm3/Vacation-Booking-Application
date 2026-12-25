# Roamly | Vacation Booking

Roamly pairs an Angular frontend (`roamly-web`) with a Spring Boot backend
(`roamly-api`) for browsing vacations and booking trips. The project began
as a WGU course assignment and grew into a full-stack portfolio application.
The Java entry point is `com.roamly.booking.RoamlyApplication`.
Spring Data REST serves the catalog as JSON. A separate checkout controller handles
orders at `POST /api/checkout/purchase`.

## Browse vacations in Angular

Start the H2 backend below, then open a second PowerShell terminal at the
repository root. With Node.js 24 installed, run

```powershell
cd frontend
npm.cmd ci
npm.cmd start
```

Open [Roamly](http://localhost:4200/vacations) to search six sample destinations,
filter by base fare per traveler, sort prices and expand excursions. The heart
button saves trips until you reload the page. The budget excludes excursions.
Existing MySQL volumes retain their original catalog.

Choose **Plan this trip** to set the number of travelers and select optional
excursions. The cart shares one party size across destinations, matching the
checkout API. Editing a trip replaces its previous selections. The cart survives
refreshes in the same tab using session storage. Choose a sample customer and
confirm the booking to save an order and see its tracking number. No payment
is processed. Customer selection is for local demos and provides no authentication.

Open [Bookings](http://localhost:4200/bookings) and select a demo customer to
see their orders, newest first. **View itinerary** opens the same receipt
shown after checkout. It shows the saved order total and current destination
and excursion names. Refreshing the receipt reads the booking from the API.
Anyone using the demo can select any customer. Use fictional data only.

If a response is lost, keep the tab open and use **Retry booking**. The cart
keeps the original request body and key and blocks edits until the outcome is
known. Closing the tab clears the session. Restarting H2 removes its orders
and retry records.

See the [frontend guide](frontend/README.md)
for tests, builds and connecting to the Docker API.

## Run with Docker Compose and MySQL

Start Docker Desktop in Linux container mode. In PowerShell at the repository
root, generate a local password once and start both services.

```powershell
if (!(Test-Path .env)) {
    "MYSQL_PASSWORD=$([guid]::NewGuid().ToString('N'))" | Set-Content .env -Encoding ascii
}
docker compose up --build -d
docker compose ps
```

If you already have a `.env`, add `MYSQL_PASSWORD` to it before starting.
Keep this ignored file for future runs. Changing it alone won't update the
password in an existing database.

The image build runs Maven verification with Java 17. MySQL 8.4 creates the
schema and loads sample data on the first start of an empty volume. The API
waits for MySQL, then validates its table mappings. Open the
[Docker catalog](http://127.0.0.1:8081/api/vacations) once Spring has started.
Use `docker compose logs api` to check startup. MySQL is accessible inside
the Compose network without taking over port 3306 on your machine.

Run `docker compose down` to remove the containers and keep bookings in the
`mysql-data` volume. Run `docker compose up -d` to start again. Changes to
initialization scripts require a separate migration for existing databases.

## Run locally with H2

Use JDK 17 or 21. From the project directory in PowerShell, run

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Open [the vacation catalog](http://127.0.0.1:8080/api/vacations) to see
Sedona and Key West. Follow the links in the JSON to explore related resources.
The local profile uses an in-memory H2 database with fictional customers.
Stopping the app discards changes.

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

## Run the tests

```powershell
.\mvnw.cmd verify
```

The Spring context test uses the local profile and loads the sample SQL.
The checkout unit tests use JUnit and Mockito to check order creation and
validation without starting Spring or connecting to a database.

To run only the checkout unit tests, use

```powershell
.\mvnw.cmd "-Dtest=CheckoutServiceImplTest" test
```

The checkout integration tests send JSON through Spring MVC using MockMvc.
They check the HTTP response and query a separate in-memory H2 database
to verify saved bookings and confirm rejected requests leave no order rows.
No running server or MySQL instance is required.

To run only the checkout integration tests, use

```powershell
.\mvnw.cmd "-Dtest=CheckoutIntegrationTest" test
```

## Continuous integration

The [Roamly CI workflow](.github/workflows/ci.yml) runs two independent Ubuntu
jobs on pushes and pull requests. Both must pass for the workflow to succeed.

| Job | Environment | Checks |
| --- | --- | --- |
| Spring Boot | Temurin JDK 17 | Maven runs the tests with H2 and packages the application. |
| Angular | Node.js 24 | npm installs locked dependencies, runs the tests once and builds for production. |

Neither job needs Docker or a running API. To investigate a failure, open
**Actions → Roamly CI**, select the run and expand the failed step in its job.
To repeat the Angular checks locally, run these commands from the repository root.

```powershell
cd frontend
npm.cmd ci
npm.cmd test -- --watch=false
npm.cmd run build -- --configuration production
```

## Use an existing MySQL database

The default profile expects a populated `full-stack-ecommerce` schema on
`localhost:3306`. Set `DB_USERNAME` and `DB_PASSWORD` in your environment
before starting the application without the local profile. The MySQL schema
must match [the booking tables](docker/schema.sql). Run [checkout-requests.sql](src/main/resources/checkout-requests.sql)
once in that schema before using keyed checkout. The local H2 profile runs
this script automatically.
