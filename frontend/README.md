# Roamly frontend

Start Spring Boot with the local H2 profile on port 8080 using the instructions
in the [project README](../README.md). From this directory with Node.js 24 and npm, run

```powershell
npm.cmd ci
npm.cmd start
```

Open http://localhost:4200/vacations. Angular forwards /api requests to Spring
through src/proxy.conf.json during development. For the Docker API, change
the target port to 8081 and restart Angular.

Run `npm.cmd test -- --watch=false` for the catalog test and `npm.cmd run build`
for a production build. A production host must route /api to Spring Boot and
serve index.html for client-side routes.
