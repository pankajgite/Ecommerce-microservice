# Refresh Config without Restart

## Overview
When you change a property in your Git repository (e.g., updating a database URL or changing a timeout value), the Config Server automatically sees the change. However, microservices that have already started do **not** automatically reload their configuration.

Restarting a microservice just to apply a configuration change defeats the purpose of high availability. Spring Cloud provides a mechanism to refresh configuration dynamically without downtime.

## @RefreshScope
To enable a Spring Bean to dynamically reload its properties, you must annotate it with `@RefreshScope`. This annotation, provided by Spring Cloud, puts the bean in a special scope.

When a refresh event occurs, Spring destroys the existing instance of the bean and creates a new one, re-injecting the latest properties from the Environment (which has just been updated by the Config Server).

```java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RefreshScope // <--- Crucial annotation
public class ConfigRefreshController {

    // This value will be updated dynamically
    @Value("${my.custom.property:default-value}")
    private String customProperty;

    @GetMapping("/property")
    public String getProperty() {
        return customProperty;
    }
}
```

## Actuator Endpoint
To trigger the refresh process, you must use Spring Boot Actuator. Actuator exposes a specific endpoint: `/actuator/refresh`.

1.  **Dependency:** Add `spring-boot-starter-actuator` to the microservice.
2.  **Configuration:** Expose the refresh endpoint in the microservice's `application.yml` (or in the centralized config repo):

    ```yaml
    management:
      endpoints:
        web:
          exposure:
            include: refresh, health, info
    ```

## Example Usage
1.  Change a property (e.g., `my.custom.property = "new value"`) in the Git repository and commit/push it.
2.  Send an empty `POST` request to the microservice's actuator refresh endpoint:
    ```bash
    curl -X POST http://localhost:9012/actuator/refresh
    ```
    *(Assuming the Order Service is running on port 9012)*
3.  The response will list the keys of the properties that were changed.
4.  The bean annotated with `@RefreshScope` will now use the new value.

## Important Notes
*   **Security:** The `/actuator/refresh` endpoint should be secured in production (e.g., using Spring Security) to prevent unauthorized users from triggering application reloads or seeing changed properties.
*   **Spring Cloud Bus:** For a large cluster of microservices, manually sending a POST request to every instance's `/refresh` endpoint is tedious. Spring Cloud Bus can be used to broadcast a refresh event to all instances via a message broker (like RabbitMQ or Kafka) when the Config Server detects a change.
