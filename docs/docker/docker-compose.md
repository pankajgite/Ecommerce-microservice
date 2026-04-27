# Docker Compose Deep Dive

## What is Docker Compose?
It is an orchestration tool that allows you to define and manage multi-container applications. Instead of running 8 different `docker run` commands with complex network flags, you define the entire state in a single declarative `docker-compose.yml` file.

## Deep Dive into the Configuration

### Networking
```yaml
networks:
  ecommerce-network:
```
By defining a custom network, Docker sets up an internal DNS server for these containers. 
**Crucial Concept:** If `order-service` and `order-db` are on the same network, `order-service` can ping the database simply using the hostname `order-db`. It does not need the internal IP address.

### Dependencies & Startup Order (`depends_on`)
```yaml
depends_on:
  - config-server
  - order-db
```
`depends_on` ensures that Docker starts the containers in the correct order. The `order-service` will not start until *after* the `config-server` and `order-db` containers have been started.

*Note: In older compose versions, this only waited for the container to start, not for the application inside (like Postgres or Spring) to be ready. For robust microservices, services must implement connection retries.*

### Volumes
```yaml
volumes:
  order-db-data:/var/lib/postgresql/data
```
Containers are ephemeral (temporary). If you delete a database container, all data is lost. 
A Volume mounts a folder from the host machine into the container. `order-db-data` is a named volume managed by Docker, ensuring that database records survive container restarts and updates.

### Service Communication Details
Because we map ports like `- "8080:8080"` for the API Gateway, external traffic (from Postman or a browser) can hit `localhost:8080`. However, internal services (like `order-service` talking to `inventory-service` via OpenFeign) route traffic entirely inside the `ecommerce-network`, never exposing that traffic to the host machine.
