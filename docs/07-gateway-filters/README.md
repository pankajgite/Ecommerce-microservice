# API Gateway Filters

## Global vs Route Filters

Spring Cloud Gateway provides two main types of filters:

### 1. Global Filters
Global filters are applied to **all** routes managed by the API Gateway. They are useful for cross-cutting concerns that need to happen for every request, such as:
*   **Logging:** Tracing every incoming request and outgoing response.
*   **Metrics Collection:** Tracking response times for all APIs.
*   **Security (Basic):** Enforcing a minimum level of security (e.g., rejecting requests without a certain header) across the board.

To create a Global Filter, you implement the `GlobalFilter` interface.

### 2. Route Filters
Route filters (often created via `GatewayFilterFactory`) are applied only to **specific routes** defined in your configuration. They are used for route-specific logic:
*   **Adding/Modifying Headers:** Injecting user details into headers before forwarding to a specific backend service.
*   **Rate Limiting:** Applying different rate limits to different APIs (e.g., stricter limits on `/payments` than `/products`).
*   **Path Rewriting:** Changing the requested URL path before routing it.
*   **Authentication/Authorization:** Verifying a JWT token specifically for routes that require it (like `/orders`).

To create a Custom Route Filter, you typically extend `AbstractGatewayFilterFactory`.

## Real Project Usage (Logging Filter)

In our project, we implemented a custom `LoggingOrdersFilter` (a Route Filter) to log specific requests going to the Order Service.

```java
// Example of a custom route filter factory
@Component
@Slf4j
public class LoggingOrdersFilter extends AbstractGatewayFilterFactory<LoggingOrdersFilter.Config> {

    public LoggingOrdersFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            log.info("Order Filter Pre: {}", exchange.getRequest().getURI());
            return chain.filter(exchange).then(Mono.fromRunnable(() -> {
                log.info("Order Filter Post: Response Status {}", exchange.getResponse().getStatusCode());
            }));
        };
    }

    public static class Config { }
}
```

## YAML Configuration Examples

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: order-service
          uri: lb://ORDER-SERVICE
          predicates:
            - Path=/orders/**
          filters:
            # Applying our custom route filter
            - name: LoggingOrders
            # Using built-in filters
            - AddRequestHeader=X-Tenant-ID, 123
            - RewritePath=/orders/(?<segment>.*), /api/v1/orders/$\{segment}
```

## Important Notes
*   **Execution Order:** Filters have an order. Pre-filters run from lowest to highest order. Post-filters run in reverse (highest to lowest). You can implement the `Ordered` interface to control this.
*   **Reactive Stack:** Spring Cloud Gateway uses WebFlux (Project Reactor). Filters must be non-blocking. Never use blocking operations (like traditional `Thread.sleep` or synchronous JDBC calls) inside a filter, as it will exhaust the event loop threads.
