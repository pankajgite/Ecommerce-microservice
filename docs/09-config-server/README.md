# Config Server (GitHub)

## What is a Centralized Config Server?
In a microservices architecture, managing configuration (like database URLs, external API keys, or application properties) across dozens of services and multiple environments (dev, staging, prod) is a nightmare. Spring Cloud Config provides a centralized server to manage these properties.

## Setup

### Config Server Setup
The Config Server is a standalone Spring Boot application. It typically points to a Git repository (like GitHub, GitLab, or Bitbucket) where the actual configuration files (e.g., `application.yml`, `order-service-dev.yml`) are stored.

**Dependency:** `spring-cloud-config-server`
**Annotation:** `@EnableConfigServer` on the main application class.

**`application.yml` (Config Server):**
```yaml
server:
  port: 8888
spring:
  cloud:
    config:
      server:
        git:
          uri: https://github.com/yourusername/microservices-config-repo.git
          default-label: main
          # Add username/password if it's a private repository
```

### Config Client Setup
Every other microservice (Order Service, Inventory Service, etc.) acts as a Config Client. When they start up, they contact the Config Server to fetch their configuration before fully initializing.

**Dependency:** `spring-cloud-starter-config`

**`bootstrap.yml` (Config Client):**
*Note: Depending on the Spring Boot version, this might be in `application.yml` or `application.properties` with `spring.config.import=optional:configserver:http://localhost:8888`.*

```yaml
spring:
  application:
    name: order-service
  cloud:
    config:
      uri: http://localhost:8888
      # Optional: Profile and Label (branch) to fetch
      profile: dev
      label: main
```

## Flow of Config Fetching

1.  A microservice (e.g., Order Service) starts.
2.  It reads its `bootstrap.yml` (or `application.yml` with imports) to find its application name (`order-service`) and the Config Server URI (`http://localhost:8888`).
3.  It makes an HTTP request to the Config Server (e.g., `http://localhost:8888/order-service/dev/main`).
4.  The Config Server pulls the latest changes from the configured Git repository.
5.  The Config Server reads the appropriate files (like `application.yml` and `order-service-dev.yml`), resolves properties, and returns them as a JSON response.
6.  The microservice loads these properties into its Spring Environment and completes its startup process.

```mermaid
sequenceDiagram
    participant Microservice
    participant ConfigServer
    participant GitHubRepository

    Microservice->>ConfigServer: Request config (App Name, Profile, Branch)
    ConfigServer->>GitHubRepository: Git pull / fetch
    GitHubRepository-->>ConfigServer: Configuration Files (.yml / .properties)
    ConfigServer-->>Microservice: Resolved properties (JSON)
    Microservice->>Microservice: Load into Environment and Startup
```

## Important Notes
*   **Security:** If you store secrets (like passwords or API keys) in your Git repository, they must be encrypted. Spring Cloud Config supports encryption and decryption (symmetric or asymmetric keys) so that the repository only contains cipher text.
*   **Startup Priority:** The Config Server must be running before the microservices that depend on it try to start.
