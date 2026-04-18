# Resilience4J

## Overview

Resilience4J is a fault tolerance library that helps make applications more resilient to failures when communicating with external systems (like other microservices or databases). It provides patterns to prevent cascading failures.

## Key Patterns

### 1. Circuit Breaker

The Circuit Breaker pattern prevents an application from repeatedly trying to execute an operation that is likely to fail, allowing it to continue without waiting for the fault to be fixed or wasting CPU cycles while determining that the fault is long-lasting.

**States:**
*   **CLOSED:** Normal operation. Requests flow freely. If failures exceed a threshold, the circuit opens.
*   **OPEN:** The circuit is open, and requests are immediately rejected (or a fallback is invoked) without hitting the external service.
*   **HALF-OPEN:** After a timeout period, the circuit allows a limited number of test requests to pass through. If they succeed, the circuit closes. If they fail, it opens again.

```mermaid
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN : Failure Threshold Exceeded
    OPEN --> HALF_OPEN : Timeout
    HALF_OPEN --> CLOSED : Success Threshold Reached
    HALF_OPEN --> OPEN : Failure Threshold Exceeded
```

### 2. Retry

The Retry pattern transparently retries a failed operation a specified number of times. It's useful for handling transient errors (e.g., a momentary network blip).

### 3. Rate Limiter

The Rate Limiter pattern restricts the number of requests a service can handle within a specific time window. This prevents a service from being overwhelmed by too many requests.

## Implementation Details

Resilience4J is often configured via `application.yml` and applied using annotations like `@CircuitBreaker`, `@Retry`, or `@RateLimiter` on methods that make external calls.

```yaml
# application.yml
resilience4j:
  circuitbreaker:
    instances:
      inventoryService:
        registerHealthIndicator: true
        slidingWindowSize: 10
        permittedNumberOfCallsInHalfOpenState: 3
        slidingWindowType: COUNT_BASED
        minimumNumberOfCalls: 5
        waitDurationInOpenState: 5s
        failureRateThreshold: 50
        eventConsumerBufferSize: 10
  retry:
    instances:
      inventoryService:
        maxAttempts: 3
        waitDuration: 2s
```

```java
// Implementation (e.g., in Order Service)
@CircuitBreaker(name = "inventoryService", fallbackMethod = "fallbackMethod")
@Retry(name = "inventoryService")
public ResponseEntity<InventoryDto> getInventoryStatus(Long productId) { ... }

// Fallback method must have the same signature plus a Throwable argument
public ResponseEntity<InventoryDto> fallbackMethod(Long productId, Throwable t) {
    // Return a default value or handle the error gracefully
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
}
```

## Real Project Usage
In this project, the Order Service uses a Circuit Breaker when communicating with the Inventory Service to prevent the Order Service from becoming unresponsive if the Inventory Service is down or slow. It also uses a Retry mechanism for transient network issues.
