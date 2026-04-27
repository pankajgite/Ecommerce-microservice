# Docker Basics

## Images vs. Containers

- **Image:** Think of an image as a class in object-oriented programming, or a blueprint. It is immutable (unchangeable). It contains the OS libraries, runtime, and your application code.
- **Container:** Think of a container as an object instantiated from a class. It is a live, running instance of an image. You can start, stop, and destroy it.

## Layers
Docker images are built in layers. Every instruction in a `Dockerfile` (like `FROM`, `COPY`, `RUN`) creates a new read-only layer.
When you build an image, Docker caches these layers. If you change a line of your code and rebuild, Docker only rebuilds the `COPY` layer containing your code and the layers after it, reusing the cached OS and Java runtime layers. This makes builds extremely fast.

## Alpine Images
In our Dockerfiles, we use `eclipse-temurin:17-jre-alpine`.
"Alpine" is a security-oriented, lightweight Linux distribution. Using an alpine-based image reduces the final image size dramatically (often by over 100MB), which speeds up pulling images and reduces the attack surface for security vulnerabilities.

## CMD vs ENTRYPOINT
Both define what command runs when the container starts, but they behave slightly differently:
- **`CMD`**: Provides defaults. If a user runs `docker run image_name echo "hello"`, the `CMD` is completely overridden by the user's command (`echo "hello"`).
- **`ENTRYPOINT`**: Is designed to *not* be overridden easily. In a microservice, you always want it to run `java -jar app.jar`. If a user passes arguments to `docker run`, they are appended as arguments to the `ENTRYPOINT` command, rather than replacing it.

## EXPOSE vs Port Mapping
- **`EXPOSE 8080` (in Dockerfile):** This is purely documentation. It tells the person reading the Dockerfile, "This application listens on port 8080 inside the container network." It does **not** make the port accessible from your laptop's browser.
- **`ports: - "8080:8080"` (in docker-compose.yml):** This is actual Port Mapping. It binds port 8080 on your physical host machine (your laptop) to port 8080 inside the isolated container network. This is required for you to hit the API Gateway from outside Docker.
