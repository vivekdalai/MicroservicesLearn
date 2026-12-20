# How Product and Order work together

Gradle starts Product and Order in parallel. When a request reaches Order, it calls Product and waits for the response before replying to the caller.

## How Gradle starts both services

From the repository root, run the following command.

```bash
./gradlew --parallel --console=plain bootRun
```

1. The root build includes `product-service` and `order-service` and applies the Spring Boot plugin to both. Each subproject gets its own `bootRun` task. [Project settings](settings.gradle) · [Root build](build.gradle)
2. `bootRun` from the root selects both matching tasks. `--parallel` lets Gradle run tasks from the two subprojects at the same time because neither task depends on the other. `--console=plain` controls how Gradle displays its output. [Gradle command-line options](https://docs.gradle.org/current/userguide/command_line_interface.html)
3. Each `bootRun` launches its application's `main` method in a separate Java process. Each application starts an embedded web server and reads its own `server.port` setting. Product listens on `8081` and Order listens on `8082`. [Spring Boot `bootRun` documentation](https://docs.spring.io/spring-boot/4.1/gradle-plugin/running.html) · [Product config](product-service/src/main/resources/application.properties) · [Order config](order-service/src/main/resources/application.properties)

```mermaid
flowchart LR
    G[Gradle] --> P[":product-service:bootRun"]
    G --> O[":order-service:bootRun"]
    P --> PS["Product JVM<br/>HTTP port 8081"]
    O --> OS["Order JVM<br/>HTTP port 8082"]
```

Either service can finish starting first. Wait until both are listening before trying the Order endpoint. To launch just one service, qualify the task with its module name, such as `./gradlew :order-service:bootRun`.

## What happens when you call Order

```bash
curl -i http://localhost:8082/orders/product/1
```

```mermaid
sequenceDiagram
    participant C as curl
    participant O as Order (8082)
    participant P as Product (8081)
    C->>O: GET /orders/product/1
    O->>P: GET /products/1
    Note over O: Order waits for Product
    P-->>O: 200 OK with product JSON
    O-->>C: 200 OK with the same JSON
```

1. Spring routes the incoming request to `OrderController.getProductForOrder(1)`, which calls `ProductClient.fetchProduct(1)`. [OrderController.java](order-service/src/main/java/com/example/microservices/order/OrderController.java)
2. `ProductClient` reads `product.service.base-url` (set to `http://localhost:8081`) and sends a blocking HTTP GET to `/products/1` using `HttpURLConnection`. Order's request thread waits for Product's response. [ProductClient.java](order-service/src/main/java/com/example/microservices/order/ProductClient.java) · [Order config](order-service/src/main/resources/application.properties)
3. Product's controller returns the sample Notebook as JSON. Order reads that JSON and returns it as its own HTTP response. You can reach Product directly with `curl -i http://localhost:8081/products/1`. [ProductController.java](product-service/src/main/java/com/example/microservices/product/ProductController.java)

## What happens if Product is unavailable

Order can start by itself. The dependency on Product comes into play when a request reaches `/orders/product/{id}`. [OrderServiceApplication.java](order-service/src/main/java/com/example/microservices/order/OrderServiceApplication.java) · [ProductClient.java](order-service/src/main/java/com/example/microservices/order/ProductClient.java)

| What happens when Order calls Product | Order's response |
| --- | --- |
| Product returns the sample record | `200 OK` with the product JSON |
| Product returns `404` for an unknown ID | `404 Not Found` |
| Product is stopped and the connection is refused | `502 Bad Gateway` |
| Connecting to Product or reading its response times out | `504 Gateway Timeout` |

The client sets separate two-second connection and read timeouts. [ProductClient.java](order-service/src/main/java/com/example/microservices/order/ProductClient.java)
