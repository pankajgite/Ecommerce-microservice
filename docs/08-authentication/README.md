# Authentication with Gateway

## Authentication Flow

### 1. Request Received
The client sends an HTTP request to the API Gateway. This request should include an authorization token (usually a JWT in the `Authorization` header).

### 2. Gateway Interception
A custom `GatewayFilterFactory` (or `GlobalFilter`) intercepts the request before it reaches the backend microservice.

### 3. Token Validation
The filter extracts the token and validates it:
*   Checks the signature against a known public key or secret.
*   Checks the expiration date (`exp` claim).
*   Optionally, checks other claims (like issuer `iss` or audience `aud`).

### 4. Decision
*   **Valid Token:** The Gateway might extract user information (like user ID or roles) from the token and inject it as new HTTP headers into the request before forwarding it to the target microservice.
*   **Invalid/Missing Token:** The Gateway immediately rejects the request, returning a `401 Unauthorized` or `403 Forbidden` status code to the client. The request never reaches the backend service.

## Request/Response Mutation

A key advantage of handling authentication at the Gateway is the ability to mutate the request.

Instead of passing the entire JWT to backend services, the Gateway can decode it and pass only the necessary information (like the user's ID) as a simple header. This offloads JWT parsing from every microservice.

```java
// Example in a Gateway Filter
public GatewayFilter apply(Config config) {
    return (exchange, chain) -> {
        ServerHttpRequest request = exchange.getRequest();

        if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
            // Reject if missing
            return this.onError(exchange, "No authorization header", HttpStatus.UNAUTHORIZED);
        }

        String authHeader = request.getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
        String token = authHeader.replace("Bearer ", "");

        try {
            // Validate Token (e.g., using a JwtUtil class)
            Claims claims = jwtUtil.getAllClaimsFromToken(token);
            
            // Mutate Request: Add User ID as a header for backend services
            ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
                    .header("X-User-Id", claims.getSubject())
                    .build();
            
            return chain.filter(exchange.mutate().request(modifiedRequest).build());
        } catch (Exception e) {
            // Reject if invalid
            return this.onError(exchange, "JWT validation failed", HttpStatus.UNAUTHORIZED);
        }
    };
}
```

## Real Project Usage
In a production setup, the Gateway often uses Spring Security's reactive support (`spring-boot-starter-oauth2-resource-server`) to validate JWTs efficiently without writing custom parsing logic, pointing it to an Identity Provider's (like Keycloak or Auth0) JWKS endpoint.
