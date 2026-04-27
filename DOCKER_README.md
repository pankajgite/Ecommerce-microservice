# Docker & Docker Compose: Quick Revision Guide

This guide is a fast-paced, high-density revision document focused entirely on Docker and Docker Compose, tailored specifically to this microservices project.

---

### 1. 🐳 What is Docker
Docker is a platform for developing, shipping, and running applications inside isolated environments called containers. Unlike Virtual Machines (VMs), containers virtualize the OS kernel, making them lightweight and extremely fast to start.

### 2. ⚙️ Why Docker in This Project
- **Consistency:** Ensures our Spring Boot services run identically everywhere.
- **Infrastructure as Code:** Defines complex infrastructure (PostgreSQL, Zipkin, Eureka) alongside code.
- **Microservices Orchestration:** Spins up the entire eCommerce ecosystem with a single command.

### 3. 🧱 Core Concepts
- **Image:** A read-only, executable template.
- **Container:** A running instance of an Image.
- **Dockerfile:** A text file containing instructions to build an Image.
- **Docker Compose:** A tool for defining and running multi-container applications via YAML.

### 4. 📄 Dockerfile Summary
Minimal structure used across services:
```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
EXPOSE 8080
```

### 5. 🐳 docker-compose Summary
Manages 8 services on a single shared network (`ecommerce-network`), defining images, ports, environment variables, volumes, and startup order (`depends_on`).

### 6. 🚀 Commands (Short)
- `docker build -t image-name .` : Build image.
- `docker run -p 8080:8080 image-name` : Run container.
- `docker ps` : List running containers.
- `docker-compose up -d` : Start all services.

### 7. 🔁 Execution Flow
1. **Maven Build** -> `.jar` file.
2. **Dockerfile Execution** -> Docker Image.
3. **Containerization** -> Container.
4. **Orchestration** -> `docker-compose up` runs everything.

---

## 📚 Detailed Guides

- [Docker Basics](docs/docker/docker-basics.md)
- [Docker Compose Deep Dive](docs/docker/docker-compose.md)
- [Docker Commands Cheat Sheet](docs/docker/docker-commands.md)
- [Docker Hub & Image Management](docs/docker/dockerhub.md)
- [Docker Debugging & Troubleshooting](docs/docker/docker-debugging.md)
