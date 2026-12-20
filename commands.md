# Commands

## Start one service

Install JDK 17 and run the command for the service you want from the repository root.

| Service | Command | Port |
| --- | --- | --- |
| Product | `./gradlew :product-service:bootRun` | 8081 |
| Order | `./gradlew :order-service:bootRun` | 8082 |

Order starts on its own. To fetch products through Order, start Product in a separate terminal or start both services together.

## Start both services

From the repository root, run the following command.

```bash
./gradlew --parallel --console=plain bootRun
```

Product runs on port `8081` and logs with a cyan `[product-service]` label.
Order runs on port `8082` and logs with a magenta `[order-service]` label.
Gradle groups parallel task output, so the second startup log can appear about 30 seconds later.
Press `Ctrl+C` to stop both services.

## Change the log colors

Each service defines its label color in `logging.pattern.console` in its own configuration file.

- [Product application.properties](product-service/src/main/resources/application.properties) uses `{cyan}`.
- [Order application.properties](order-service/src/main/resources/application.properties) uses `{magenta}`.

Change the color in braces after the service label, then restart the services. The `spring.output.ansi.enabled` setting keeps the colors visible when Gradle captures the logs.

## Follow requests in the logs

The console shows each Spring MVC request and its response status. A call to `/orders/product/1` produces an Order entry for that path and a Product entry for `/products/1`.

Tomcat also writes one access log entry per request to `build/tomcat/<service-name>/logs/` relative to each service's working directory. With `bootRun`, that directory is the service module.

## Fetch the dummy product

With both services running, call Product directly or fetch the same record through Order.

```bash
curl -fsS http://localhost:8081/products/1
curl -fsS http://localhost:8082/orders/product/1
```

Both calls return `{"id":1,"name":"Notebook","price":19.99}`.
Use any other numeric ID to see an HTTP 404 response.

Order uses Java's `HttpURLConnection` in
[ProductClient.java](order-service/src/main/java/com/example/microservices/order/ProductClient.java).
Set `product.service.base-url` in
[Order application.properties](order-service/src/main/resources/application.properties)
to point it at a different Product service host or port.
