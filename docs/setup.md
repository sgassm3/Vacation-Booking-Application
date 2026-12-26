# Development setup

[Back to Roamly](../README.md) · [Angular guide](../frontend/README.md) · [REST API](api.md)

## Run with Docker Compose and MySQL

Compose runs Spring Boot and MySQL. The API image includes the Angular
production build. Open [Roamly](http://127.0.0.1:8081) after startup.
Use a separate Angular development server only for live frontend edits.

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

To use the Docker API from Angular, change the target in [the development proxy](../frontend/src/proxy.conf.json) to `http://127.0.0.1:8081` and restart Angular. Restore port 8080 for H2. Use a fresh browser tab when switching databases to avoid submitting an old cart.

## Run locally with H2

Use JDK 17 or 21. From the project directory in PowerShell, run

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Open [the vacation catalog](http://127.0.0.1:8080/api/vacations) to see
Sedona and Key West. Follow the links in the JSON to explore related resources.
The local profile uses an in-memory H2 database with fictional customers.
Stopping the app discards changes.

## Use an existing MySQL database

The default profile expects a populated `full-stack-ecommerce` schema on
`localhost:3306`. Set `DB_USERNAME` and `DB_PASSWORD` in your environment
before starting the application without the local profile. The MySQL schema
must match [the booking tables](../docker/schema.sql). Run [checkout-requests.sql](../src/main/resources/checkout-requests.sql)
once in that schema before using keyed checkout. The local H2 profile runs
this script automatically.

## Focused verification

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

On macOS or Linux, substitute `sh ./mvnw` and `npm` for the Windows commands. For build failures open **Actions → Roamly CI** and inspect the failing step in the Spring Boot or Angular job.
