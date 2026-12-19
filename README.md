# Microservices Learning

This repository contains three Spring Boot applications. Product serves a sample product, Order looks it up over HTTP, and Eureka runs a standalone service registry.

## Run a service

Install JDK 17 and run the command for the service you want from the repository root. Use separate terminals to run multiple services at once.

| Service | Command | URL |
| --- | --- | --- |
| Product | `./gradlew :product-service:bootRun` | <http://localhost:8081/products/1> |
| Order | `./gradlew :order-service:bootRun` | <http://localhost:8082/orders/product/1> |
| Eureka | `(cd eurekaServer && ./mvnw spring-boot:run)` | <http://localhost:8080/> |

Product and Order are Gradle subprojects. Eureka has its own Maven build. Order starts independently and needs Product running to serve `/orders/product/1` successfully. It calls `http://localhost:8081` by default, and neither application requires Eureka.

Build the applications with `./gradlew :product-service:build`, `./gradlew :order-service:build`, or `(cd eurekaServer && ./mvnw package)`.

See [commands.md](commands.md) to run Product and Order together and try both HTTP endpoints.
