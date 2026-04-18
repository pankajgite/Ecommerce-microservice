# Zipkin & Micrometer

## Distributed Tracing Concept
In a monolithic application, tracking a user's request is relatively simple: you follow the thread of execution in a single codebase. In a microservices architecture, a single user request can span multiple independent services, databases, and message brokers.

Distributed tracing solves this problem by assigning unique identifiers to requests as they travel through the system, allowing you to reconstruct the entire journey.

## TraceId & SpanId
*   **TraceId:** A globally unique identifier assigned to a single end-to-end request (e.g., "Create Order"). This ID is generated at the entry point (like the API Gateway) and passed along to every subsequent service involved in fulfilling that request.
*   **SpanId:** A unique identifier representing a single unit of work within a trace (e.g., "Order Service calling Inventory Service" or "Inventory Service querying the database"). A single trace is composed of multiple spans.

## Flow Across Services

1.  A user sends a request to the API Gateway.
2.  The Gateway generates a unique `TraceId` (e.g., `A1B2C3D4`) and a `SpanId` for its own work.
3.  The Gateway forwards the request to the Order Service, injecting the `TraceId` and its `SpanId` (as the parent span) into the HTTP headers (typically `X-B3-TraceId`, `X-B3-SpanId`, `X-B3-ParentSpanId`).
4.  The Order Service receives the request, extracts the `TraceId`, and generates a new `SpanId` for its specific work.
5.  When the Order Service calls the Inventory Service via Feign, it again injects the same `TraceId` and its new `SpanId` into the outgoing request headers.
6.  Throughout this process, each service asynchronously sends "spans" (timing data, metadata, and the IDs) to a centralized tracing server (Zipkin).

```mermaid
sequenceDiagram
    participant Client
    participant API_Gateway
    participant Order_Service
    participant Inventory_Service
    participant Zipkin_Server

    Client->>API_Gateway: Request (No IDs)
    Note over API_Gateway: Generate TraceId: 1234, SpanId: A
    API_Gateway->>Zipkin_Server: Send Span A
    API_Gateway->>Order_Service: Request (TraceId: 1234, SpanId: B, Parent: A)
    Note over Order_Service: Extract TraceId: 1234, Generate SpanId: B
    Order_Service->>Zipkin_Server: Send Span B
    Order_Service->>Inventory_Service: Request (TraceId: 1234, SpanId: C, Parent: B)
    Note over Inventory_Service: Extract TraceId: 1234, Generate SpanId: C
    Inventory_Service->>Zipkin_Server: Send Span C
```

## Setup (Spring Boot 3 / Micrometer)
Spring Boot 3 replaced Spring Cloud Sleuth with the Micrometer Observation API for tracing.

**Dependencies (in all microservices):**
```xml
<!-- Core tracing support -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
<!-- Sends trace data to Zipkin -->
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
```

**Configuration (`application.yml`):**
```yaml
management:
  tracing:
    sampling:
      probability: 1.0 # 100% of requests are traced (lower in production)
  zipkin:
    tracing:
      endpoint: http://localhost:9411/api/v2/spans
```

**Running Zipkin:**
The easiest way is via Docker:
`docker run -d -p 9411:9411 openzipkin/zipkin`

You can then view the traces in the Zipkin UI at `http://localhost:9411`.
