# Microservices Learning

Product and Order are Spring Boot applications in separate Gradle subprojects. Product serves a sample product, and Order looks it up over HTTP.

## Run a service

See [commands.md](commands.md) to run either service independently, start both together, or try the HTTP endpoints.

See [how Product and Order work together](service-flow.md) for diagrams of the Gradle startup and the HTTP request flow.

## Build a service

Run `./gradlew :product-service:build` or `./gradlew :order-service:build` from the repository root.
