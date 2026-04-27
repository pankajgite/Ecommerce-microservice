# Docker Hub & Image Management

## Docker Hub Commands

- **Login:**
  ```bash
  docker login
  ```
  Authenticates you with Docker Hub. Required before pushing private images or bypassing pull rate limits.

- **Tagging an Image:**
  ```bash
  docker tag local-image:latest username/repo-name:tag
  ```
  Creates an alias for an image. The target name must match the Docker Hub repository format.

- **Pushing an Image:**
  ```bash
  docker push username/repo-name:tag
  ```
  Uploads the tagged image to a Docker Registry (like Docker Hub).

- **Pulling an Image:**
  ```bash
  docker pull username/repo-name:tag
  ```
  Downloads an image from the registry. (Done automatically if `docker run` or `docker-compose up` can't find the image locally).

## Naming Conventions & Tagging

**Format:** `[registry/][username/][repository]:[tag]`

- `unknownbyte/api-gateway:latest`
  - `unknownbyte`: The Docker Hub username or organization.
  - `api-gateway`: The name of the specific service/repository.
  - `latest`: The tag. By convention, `latest` refers to the most recent stable build, but it's best practice in production to use specific version numbers (e.g., `v1.0.2`) to ensure repeatable deployments.

## Why Tagging Matters
- Version control for infrastructure.
- Rollbacks are easy: if `v2.0` breaks, you just update `docker-compose.yml` to pull `v1.9` and redeploy.
