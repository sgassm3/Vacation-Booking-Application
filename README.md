# Roamly · Vacation booking

**[Try the live Roamly demo](https://roamly-booking-2gbw.onrender.com/)** · The first visit may take about a minute while the server wakes up.

[![CI workflow](https://img.shields.io/badge/GitHub_Actions-Roamly_CI-243746)](.github/workflows/ci.yml)
[![Local tests](https://img.shields.io/badge/local_tests-51_passed-106454)](#tests-and-continuous-integration)
![Java 17](https://img.shields.io/badge/Java-17-b54b29)
![Spring Boot 3.3.6](https://img.shields.io/badge/Spring_Boot-3.3.6-34633d)
![Angular 21](https://img.shields.io/badge/Angular-21-a63152)
![MySQL 8.4](https://img.shields.io/badge/MySQL-8.4-235c79)

Roamly lets travelers compare six US destinations, build a multi-stop trip and review previous bookings. The Spring Boot API recalculates every order from catalog prices. If the browser loses the confirmation, it can retry the same booking and recover the original tracking number.

[Run locally](#run-locally) · [Architecture](#architecture) · [Database design](docs/database.md) · [REST API](docs/api.md) · [Docker setup](docs/setup.md) · [Render demo setup](docs/render.md)

![Roamly's destination search, budget filter and illustrated cards for Sedona, Key West and Lake Tahoe](docs/screenshots/catalog.png)

## The booking flow

Two travelers choose Sedona at $495 each and a guided hike at $55 each. The cart and the saved order both total **$1,100**. The receipt links back to the customer's booking history.

| 1. Choose travelers and excursions | 2. Review the cart | 3. Get a receipt |
| --- | --- | --- |
| ![Mobile trip planner with two travelers and the guided hike selected](docs/screenshots/trip.png) | ![Mobile checkout with a sample customer and the trip total](docs/screenshots/checkout.png) | ![Mobile booking confirmation with tracking number and itinerary](docs/screenshots/receipt.png) |

## Run locally

Use **JDK 17 or 21**, **Node.js 24** and npm. The Maven wrapper is included. From the repository root, open two PowerShell terminals.

**Terminal 1 · Spring Boot with H2**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

**Terminal 2 · Angular**

```powershell
cd frontend
npm.cmd ci
npm.cmd start
```

Open [Roamly](http://localhost:4200/vacations), select **Plan this trip**, add a destination to the cart and choose a sample customer. After checkout, open [Bookings](http://localhost:4200/bookings) and select the same customer to retrieve the order. You can also [browse the JSON catalog](http://127.0.0.1:8080/api/vacations).

**Demo scope.** Anyone can select a sample customer and see their bookings. Use fictional data only. The app has no account authentication or payment processing. H2 resets when the backend stops. For persistent orders, follow the [MySQL and Docker guide](docs/setup.md).

## Architecture

```mermaid
flowchart LR
    UI["Angular · TypeScript"] -->|Browse and review| REST["Spring Data REST"]
    UI -->|Submit JSON| API["Checkout controller"]
    API --> Requests["CheckoutRequests"]
    Requests -->|Validate and price| Service["CheckoutServiceImpl"]
    REST --> JPA["JPA repositories"]
    Service --> JPA
    Requests -->|Reserve key via JDBC| DB[("H2 or MySQL")]
    JPA --> DB
```

- **Pricing.** The [Angular cart](frontend/src/app/cart.service.ts) calculates in cents for immediate feedback. The [checkout service](src/main/java/com/roamly/booking/services/CheckoutServiceImpl.java) loads the selected records by ID, checks excursion ownership and uses Java `BigDecimal` to verify the total before saving.
- **Retries.** [CheckoutRequests](src/main/java/com/roamly/booking/services/CheckoutRequests.java) reserves a unique key and writes the order in one database transaction. A concurrent retry with the same key and body receives the original tracking number. A different body returns HTTP 409. [Try the API example](docs/api.md#try-a-retry).
- **History.** The [booking service](frontend/src/app/booking.service.ts) follows links from Spring Data REST when a customer opens an itinerary. Receipts use the stored order total and current catalog names. [See the table relationships](docs/database.md).

## Tests and continuous integration

The [GitHub Actions workflow](.github/workflows/ci.yml) runs independent Spring Boot and Angular jobs on pushes and pull requests. Neither job requires a running API or Docker.

| Suite | Locally verified | What it checks |
| --- | ---: | --- |
| [Java unit tests](src/test/java/com/roamly/booking/services/CheckoutServiceImplTest.java) and [cart regression test](src/test/java/com/roamly/booking/entities/CartTest.java) | 21 | Validation, pricing, customer data and cart relationships |
| [MockMvc integration tests](src/test/java/com/roamly/booking/controllers/CheckoutIntegrationTest.java) | 13 | HTTP responses, H2 records, rejected purchases and concurrent retries |
| [Spring context](src/test/java/com/roamly/booking/RoamlyApplicationTests.java) | 1 | Application startup with the local profile |
| [Angular and Vitest](frontend/src/app/) | 16 | Catalog filters, saved trips, cart totals, retries and history |

Run these commands from the root after installing the frontend dependencies.

```powershell
.\mvnw.cmd verify
cd frontend
npm.cmd test -- --watch=false
npm.cmd run build -- --configuration production
```

## Project background

Roamly began as a Western Governors University Java backend assignment. The [course milestone](https://github.com/sgassm3/Vacation-Booking-Application/tree/12eccf3bf820e481f25378160fa087938062f07a) included the entity model, repositories and basic checkout service.

The portfolio work added the Angular application and illustrations, server-side price verification, retry handling, automated tests, GitHub Actions, a standalone H2 demo and Docker Compose with MySQL. The original course attribution remains in [RestDataConfig](src/main/java/com/roamly/booking/config/RestDataConfig.java).
