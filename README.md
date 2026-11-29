# Payment service

This mock Spring Boot service uses Java 17 and Maven. Its release endpoint gives you a visible way to test a deployment and a rollback. It uses sample data and has no database or payment provider dependencies.

## Build and run

Use a Java 17 JDK. The first build downloads Maven and its dependencies.

On Windows, run these commands from the directory containing `pom.xml`.

```powershell
.\mvnw.cmd -B clean verify
java -jar .\target\payment-service.jar
```

On Linux or macOS, run `sh ./mvnw -B clean verify` and `java -jar target/payment-service.jar`. With Maven already installed, you can run `mvn -B clean verify` on any platform.

The build runs one unit test and starts a local server on a random port for the HTTP integration tests. A successful `verify` produces the executable JAR at `target/payment-service.jar` and the JaCoCo XML report at `target/site/jacoco/jacoco.xml` for SonarQube.

## Runtime endpoints

The service listens on port 8080 by default.

| GET path | Expected result |
| --- | --- |
| `/api/payments/status` | `{"service":"payment-service","release":"v1"}` |
| `/actuator/health/readiness` | HTTP 200 and a status of `UP` when the app can receive traffic |
| `/actuator/health/liveness` | HTTP 200 and a status of `UP` when the app is live |
| `/actuator/prometheus` | Prometheus metrics, including HTTP request latency buckets once the service has handled a request |

The smoke test for the first release is `GET /api/payments/status` with a check for `release=v1`. For the rollout exercise, change `payment.service.release` to `v2` in `src/main/resources/application.properties` and build a second image. The unit and integration tests supply their own release values, so they run against either release.
