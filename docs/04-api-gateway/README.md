# Spring Cloud API Gateway

## Overview
An API Gateway acts as the single entry point for all client requests in a microservices architecture. It provides a unified interface and hides the internal complexities of the system from clients.

## Key Concepts
- **Route:** The fundamental building block of the gateway. It consists of an ID, a destination URI, a collection of predicates, and a collection of filters.
- **Predicate:** This is a Java 8 Function predicate. It allows you to match on anything from the HTTP request, such as headers or parameters.
- **Filter:** These are instances of Spring Framework `GatewayFilter` that have been constructed with a specific factory. They allow you to modify requests and responses before or after sending the downstream request.

## Request Flow

```mermaid
graph TD
    Client --> API_Gateway[API Gateway]
    
    API_Gateway -->|"Predicate Match (e.g., /orders/**)"| OrderService[Order Service]
    API_Gateway -->|"Predicate Match (e.g., /inventory/**)"| InventoryService[Inventory Service]
```

## How it Works
1. A client makes a request to the API Gateway.
2. The Gateway checks its routing configuration to find a matching route based on predicates (e.g., matching the request path `/orders`).
3. If a match is found, the Gateway applies any configured pre-filters (e.g., adding headers, authentication).
4. The request is forwarded to the destination URI (often resolved via Eureka, e.g., `lb://ORDER-SERVICE`).
5. After the backend service responds, post-filters can modify the response before it is sent back to the client.

## Configuration Details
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
            - AddRequestHeader=X-Request-From, API-Gateway
```
*Note: `lb://` tells the Gateway to use the LoadBalancer to resolve the service name via Eureka.*

## Real Project Usage
In this project, the API Gateway handles routing to the `order-service` and `inventory-service`. It also includes custom filters for logging and authentication (see [API Gateway Filters](../07-gateway-filters/README.md) and [Authentication](../08-authentication/README.md)).
