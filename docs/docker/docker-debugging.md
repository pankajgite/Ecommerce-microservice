# Docker Debugging & Troubleshooting

## Core Debugging Commands

- **View Logs:**
  ```bash
  docker logs container_id
  docker logs -f container_id # Follow live logs
  docker-compose logs -f service-name # Logs for specific compose service
  ```
  *Use this first to see Spring Boot exceptions or database initialization errors.*

- **Execute Interactive Shell:**
  ```bash
  docker exec -it container_id /bin/sh # For Alpine based images
  docker exec -it container_id bash    # For Ubuntu/Debian based images
  ```
  *Allows you to look inside a running container to check files, environment variables, or run network tests (like `ping` or `curl`).*

## Common Issues & Solutions

### 1. Container Not Starting / Exiting Immediately
- **Cause:** The main process (the Java app) crashed. A container only lives as long as its main process.
- **Fix:** Run `docker logs container_id`. Usually, it's a missing environment variable, a bad database connection, or a syntax error in application.yml.

### 2. Database Connection Issues
- **Cause:** The microservice tries to connect to `localhost:5432` instead of the database container name.
- **Fix:** In Docker network, `localhost` inside a container means *that specific container*, not the host machine or other containers. Update your Spring Config to point to `jdbc:postgresql://order-db:5432/order-db`.

### 3. Port Conflicts
- **Error:** `Bind for 0.0.0.0:8080 failed: port is already allocated.`
- **Cause:** Another application on your host machine (or another container) is already using port 8080.
- **Fix:** Change the host mapping in docker-compose:
  ```yaml
  ports:
    - "8081:8080" # Map host 8081 to container 8080
  ```

### 4. Code Changes Not Reflecting
- **Cause:** Docker is using a cached image.
- **Fix:** Rebuild the jar (`mvn clean package`), then force a Docker rebuild without cache:
  ```bash
  docker-compose build --no-cache
  docker-compose up -d
  ```
