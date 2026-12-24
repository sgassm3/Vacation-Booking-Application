# Vacation Booking API

This Spring Boot backend exposes a vacation catalog and accepts booking requests.
Spring Data REST serves the catalog as JSON. A separate checkout controller handles
orders at `POST /api/checkout/purchase`.

## Run locally

Use JDK 17 or 21. From the project directory in PowerShell, run

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Open [the vacation catalog](http://127.0.0.1:8080/api/vacations) to see
Sedona and Key West. Follow the links in the JSON to explore related resources.
The local profile uses an in-memory H2 database with fictional customers.
Stopping the app discards changes.

## Run the tests

```powershell
.\mvnw.cmd verify
```

The Spring context test uses the local profile and loads the sample SQL.

## Use an existing MySQL database

The default profile expects a populated `full-stack-ecommerce` schema on
`localhost:3306`. Set `DB_USERNAME` and `DB_PASSWORD` in your environment
before starting the application without the local profile. The MySQL schema
is not included. Startup leaves existing tables and customer data alone.
