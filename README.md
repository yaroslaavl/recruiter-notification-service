# Notification Service

This Spring Boot service handles email verification and in-app notifications in Recruiter App. It runs on port `8081` by default.

## What it does

- Sends and verifies registration email codes through endpoints under `/api/v1/mail`.
- Returns a user's in-app notifications.
- Consumes notification events from the user, recruiting, and communication Kafka topics.
- Stores processed notifications in PostgreSQL and sends failed Kafka records to `.DLT` topics.

## Dependencies

Java 21, PostgreSQL, Redis, a mail server, Kafka, Schema Registry, Keycloak, and Consul. This service uses the `recruiter-event-contract` Maven library for Kafka events. Install that library locally before building this service if it is not available from a Maven repository.

## Run locally

Start the required infrastructure, then run:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

For macOS or Linux, use `./mvnw` instead of `.\mvnw.cmd`.

Shared settings and topic names are in [application.yml](src/main/resources/application.yml). Connection settings are in [application-local.yml](src/main/resources/application-local.yml); [application-dev.yml](src/main/resources/application-dev.yml) uses environment variables for deployment.
