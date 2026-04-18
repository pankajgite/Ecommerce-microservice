# Introduction to Microservices

## Monolith vs Microservices

### Monolithic Architecture
A monolithic application is built as a single unified unit. All components (UI, business logic, data access) are packaged and deployed together.

**Pros:**
*   Simple to develop initially.
*   Easy to test and deploy.
*   Straightforward debugging.

**Cons:**
*   **Scalability:** You must scale the entire application, even if only one module has high traffic.
*   **Agility:** A small change requires redeploying the entire application.
*   **Technology Lock-in:** It's hard to adopt new technologies; the whole app must use the same stack.
*   **Reliability:** A bug in one module (e.g., memory leak) can bring down the entire system.

### Microservices Architecture
Microservices architecture breaks down an application into a collection of small, independent, loosely coupled services. Each service focuses on a specific business capability.

**Advantages:**
*   **Independent Deployment:** Services can be updated and deployed without affecting others.
*   **Targeted Scaling:** Only the services experiencing high load need to be scaled.
*   **Technology Diversity:** Each service can use the best technology stack for its specific task.
*   **Fault Isolation:** If one service fails, the rest of the application can often continue functioning.

**Challenges:**
*   **Complexity:** Managing multiple distributed systems is inherently more complex.
*   **Data Management:** Ensuring data consistency across multiple databases can be difficult (Distributed Transactions).
*   **Testing:** End-to-end testing becomes more complicated.
*   **Observability:** Tracking requests across multiple services requires specialized tools (like Zipkin/ELK).

## Interview Points
*   **When NOT to use Microservices?** If the team is small, the domain is not complex, or rapid initial development is the priority, a monolith is often a better starting point. Microservices introduce significant operational overhead.
*   **Bounded Context:** A central concept in Domain-Driven Design (DDD). It means each microservice should have its own clearly defined boundary, data model, and database. Services should communicate via APIs, not by sharing databases.
