# Docker Commands Cheat Sheet

## 🖼️ Image Commands
- **Build Image:** `docker build -t image_name:tag .` *(Builds using Dockerfile in current directory)*
- **List Images:** `docker images`
- **Delete Image:** `docker rmi image_id`
- **Prune Images:** `docker image prune -a` *(Removes all unused images to save disk space)*

## 📦 Container Commands
- **Run (Foreground):** `docker run -p host_port:container_port image_name`
- **Run (Detached/Background):** `docker run -d -p host_port:container_port image_name`
- **List Running:** `docker ps`
- **List All (inc. stopped):** `docker ps -a`
- **Stop:** `docker stop container_id`
- **Kill:** `docker kill container_id` *(Force stop)*
- **Remove:** `docker rm container_id`
- **Prune Containers:** `docker container prune` *(Removes all stopped containers)*

## 🐛 Debugging Commands
- **Logs:** `docker logs container_id`
- **Follow Logs:** `docker logs -f container_id`
- **Interactive Shell (sh):** `docker exec -it container_id /bin/sh`
- **Interactive Shell (bash):** `docker exec -it container_id bash`
- **Inspect:** `docker inspect container_id` *(View low-level details like IP address, volumes, network config)*

## 🐳 Docker Compose Commands
*(Run these in the directory containing `docker-compose.yml`)*
- **Start All (Detached):** `docker-compose up -d`
- **Stop All:** `docker-compose stop`
- **Stop & Remove All:** `docker-compose down`
- **Stop, Remove & Delete Data Volumes:** `docker-compose down -v` *(WARNING: Wipes database data!)*
- **View All Logs:** `docker-compose logs -f`
- **View Specific Service Logs:** `docker-compose logs -f service_name`
- **Force Rebuild:** `docker-compose build --no-cache`
