# Service Registration with Eureka

## What is Service Discovery?
In a microservices architecture, services often need to call each other. Because service locations (IP addresses and ports) can change dynamically due to scaling, failures, or deployments, hardcoding these locations is unmanageable. Service Discovery acts as a dynamic directory where services register themselves and look up other services by name.

## Eureka Server & Client

*   **Eureka Server:** The centralized registry. It maintains a list of all available service instances.
*   **Eureka Client:** Every microservice acts as a client. Upon startup, it registers its IP, port, and service name with the Eureka Server. When it needs to call another service, it queries Eureka to find the destination's location.

## Eureka Lifecycle

1.  **Registration:** A microservice starts up and registers its coordinates with Eureka.
2.  **Heartbeat:** The microservice continuously sends heartbeats (default every 30 seconds) to tell Eureka it is still alive.
3.  **Discovery:** When Service A wants to call Service B, Service A asks Eureka for Service B's details. The Eureka Client often caches this information locally so it doesn't have to query the server for every request.
4.  **Health Check:** Eureka relies on heartbeats to determine health, although it can be integrated with Spring Boot Actuator for deeper health checks (e.g., checking database connections).
5.  **Eviction:** If Eureka stops receiving heartbeats from a service instance for a certain period (default 90 seconds), it evicts the instance from its registry, assuming it has failed.

```mermaid
sequenceDiagram
    participant Microservice1
    participant EurekaServer
    participant Microservice2

    Microservice1->>EurekaServer: Register (Name, IP, Port)
    Microservice2->>EurekaServer: Register (Name, IP, Port)
    
    loop Every 30 seconds
        Microservice1->>EurekaServer: Heartbeat
        Microservice2->>EurekaServer: Heartbeat
    end
    
    Microservice1->>EurekaServer: Lookup "Microservice2"
    EurekaServer-->>Microservice1: Returns [IP:Port]
    Microservice1->>Microservice2: API Call
```

## Configuration

**Eureka Server (`application.yml`):**
```yaml
server:
  port: 8761
eureka:
  client:
    register-with-eureka: false
    fetch-registry: false
```

**Eureka Client (`application.yml`):**
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

## Interview Notes
*   **Why disable `register-with-eureka` and `fetch-registry` on the server?** Because the server itself doesn't need to register as a service or fetch the registry from itself.
*   **Client-side Load Balancing:** When a client fetches a list of instances from Eureka (say, three instances of Inventory Service), it uses a load balancer (like Spring Cloud LoadBalancer) to distribute requests among them.
