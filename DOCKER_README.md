# Docker & Docker Compose: Quick Revision Guide

This guide is a fast-paced, high-density revision document focused entirely on Docker and Docker Compose, tailored specifically to this microservices project.

---

### 1. 🐳 What is Docker
Docker is a platform for developing, shipping, and running applications inside isolated environments called containers. Unlike Virtual Machines (VMs) that virtualize hardware and run full guest OSs, containers virtualize the OS kernel, making them lightweight and extremely fast to start.

---

### 2. ⚙️ Why Docker in This Project
- **Consistency:** Ensures our Spring Boot services (API Gateway, Order, Inventory) run identically on a developer's laptop, in CI/CD, and in production.
- **Infrastructure as Code:** We define complex infrastructure (PostgreSQL databases, Zipkin, Eureka) alongside our code without installing anything locally.
- **Microservices Orchestration:** Managing 8+ independent components manually is error-prone. Docker Compose allows spinning up the entire eCommerce ecosystem with a single command.

---

### 3. 🧱 Core Concepts
- **Image:** A read-only, executable template containing code, runtime, libraries, and environment variables (e.g., `unknownbyte/api-gateway`).
- **Container:** A running instance of an Image. You can start, stop, and delete them.
- **Dockerfile:** A text file containing instructions to build a Docker Image.
- **Docker Compose:** A tool for defining and running multi-container applications via a declarative YAML file.

---

### 4. 📄 Dockerfile Breakdown
All microservices in this project use an identical, minimal Dockerfile structure:

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
EXPOSE 8080
```

**Instruction Summary:**
- **`FROM`**: Defines the base image. `eclipse-temurin:17-jre-alpine` provides a minimal Java 17 runtime (Alpine Linux based for smaller size).
- **`WORKDIR`**: Sets the working directory inside the container to `/app`. Subsequent commands run here.
- **`COPY`**: Copies the compiled Spring Boot `.jar` from the host (`target/*.jar`) into the container's `/app` directory, renaming it to `app.jar`.
- **`ENTRYPOINT`**: Specifies the primary command to run when the container starts. Here, it launches the Spring Boot application.
- **`EXPOSE`**: Documents the port the container listens on (e.g., `8080` for Gateway/Inventory/Order, `8888` for Config, `8761` for Discovery). It does *not* publish the port to the host machine.

---

### 5. 🐳 docker-compose.yml Breakdown
This project uses Docker Compose to manage 8 services on a single shared network.

```yaml
version: "3.8"

services:
  order-db:
    image: postgres
    container_name: order-db
    environment:
      - POSTGRES_DB=order-db
      - POSTGRES_USER=user
      - POSTGRES_PASSWORD=password
    networks:
      - ecommerce-network
    volumes:
      - order-db-data:/var/lib/postgresql/data

  order-service:
    image: unknownbyte/order-server
    container_name: order-server
    networks:
      - ecommerce-network
    depends_on:
      - config-server
      - zipkin
      - order-db
```

**Key Components:**
- **`services`**: Defines individual containers (e.g., `order-service`, `order-db`, `zipkin`).
- **`image`**: Specifies the Docker image to use (either pulled from Docker Hub like `postgres` or custom-built like `unknownbyte/order-server`).
- **`container_name`**: Overrides the default generated container name.
- **`ports`**: Maps `host_port:container_port` (e.g., Gateway `8080:8080` or Zipkin `9411:9411`). Only these ports are accessible from outside Docker.
- **`environment`**: Injects environment variables (crucial for PostgreSQL setup).
- **`volumes`**: Mounts persistent data. `order-db-data` prevents database wipeouts when the container stops.
- **`depends_on`**: Controls startup order. `order-service` waits for `order-db` and `config-server` to start first.
- **`networks`**: Connects containers. Because they share `ecommerce-network`, `order-service` can connect to PostgreSQL using `jdbc:postgresql://order-db:5432` — Docker handles the DNS resolution automatically using the `container_name`.

---

### 6. 🚀 Commands Cheat Sheet

**Image Management:**
- `docker build -t image-name .` : Build an image from a Dockerfile in the current directory.
- `docker images` : List local images.
- `docker rmi image_id` : Remove an image.

**Container Management:**
- `docker run -p 8080:8080 image-name` : Start a container (port mapping).
- `docker ps` : List running containers.
- `docker ps -a` : List all containers (including stopped).
- `docker stop container_id` : Gracefully stop a container.
- `docker rm container_id` : Remove a stopped container.
- `docker logs container_id` : View container logs (`-f` to follow).

**Docker Compose:**
- `docker-compose up -d` : Start all services in detached (background) mode.
- `docker-compose down` : Stop and remove all containers, networks.
- `docker-compose down -v` : Stop containers AND wipe named volumes (e.g., wipe databases).
- `docker-compose logs -f service-name` : View logs for a specific service.

---

### 7. 🔁 Execution Flow

1.  **Code** (.java files)
2.  **Maven Build** (`mvn clean package`) -> Produces `.jar` files.
3.  **Dockerfile Execution** (`docker build`) -> Takes the base JRE image, injects the `.jar`, and produces a **Docker Image**.
4.  **Containerization** (`docker run`) -> The image runs as a live **Container**.
5.  **Orchestration** (`docker-compose up`) -> Coordinates multiple images to spin up the entire architecture (Databases -> Config -> Discovery -> Microservices -> Gateway).

---

### 8. 🧩 How Docker is Used in THIS Project

- **Total Containerization:** Every component is containerized. There are NO local installs required for Java, PostgreSQL, or Zipkin.
- **Infrastructure Services:** We pull standard images for `postgres` and `openzipkin/zipkin`.
- **Custom Services:** We use custom images for `api-gateway`, `order-service`, `inventory-service`, `config-server`, and `discovery-service` (tagged as `unknownbyte/*`).
- **Data Persistence:** Using named volumes (`order-db-data`, `inventory-db-data`) ensures that product and order records survive a `docker-compose down`.
- **Internal Networking:** Only the Gateway (8080) and Zipkin (9411) expose ports to the host machine. Order and Inventory services are completely hidden inside `ecommerce-network` and can only be reached *through* the API Gateway.

---

### 9. ⚡ Quick Revision Section

- **Dockerfile** = The recipe/blueprint for an image.
- **Image** = The immutable, packaged application.
- **Container** = The running instance of an image.
- **Volume** = Persistent disk storage for databases.
- **Network** = Allows containers to talk using their names (DNS).
- **Compose** = One-click YAML orchestration for multiple containers.
- **Port Mapping (`-p host:container`)** = Exposing internal services to the outside world.
