# Java Spring Boot Microservices Architecture

## Overview
This project demonstrates a complete, production-ready microservices architecture built with Spring Boot and Spring Cloud. It encompasses various essential patterns and tools such as Service Discovery, API Gateway, Distributed Tracing, Centralized Configuration, and Centralized Logging.

## High-Level Architecture
The architecture consists of multiple microservices interacting with each other through an API Gateway, with supporting infrastructure services for configuration, discovery, and observability.

```mermaid
graph TD
    Client --> API_Gateway[API Gateway]
    
    API_Gateway --> OrderService[Order Service]
    API_Gateway --> InventoryService[Inventory Service]
    
    OrderService -.-> |Feign| InventoryService
    
    OrderService -.-> Eureka[Eureka Service Registry]
    InventoryService -.-> Eureka
    API_Gateway -.-> Eureka
    
    OrderService -.-> ConfigServer[Config Server]
    InventoryService -.-> ConfigServer
    API_Gateway -.-> ConfigServer
    
    OrderService -.-> Zipkin[Zipkin Server]
    InventoryService -.-> Zipkin
    
    OrderService -.-> Logstash[Logstash]
    InventoryService -.-> Logstash
    Logstash --> Elasticsearch[Elasticsearch]
    Elasticsearch --> Kibana[Kibana]
```

## Table of Contents
1. [Introduction to Microservices](docs/01-introduction/README.md)
2. [Inventory / E-commerce System Setup](docs/02-system-setup/README.md)
3. [Service Registration with Eureka](docs/03-eureka/README.md)
4. [Spring Cloud API Gateway](docs/04-api-gateway/README.md)
5. [OpenFeign Communication](docs/05-feign/README.md)
6. [Resilience4J](docs/06-resilience4j/README.md)
7. [API Gateway Filters](docs/07-gateway-filters/README.md)
8. [Authentication with Gateway](docs/08-authentication/README.md)
9. [Config Server (GitHub)](docs/09-config-server/README.md)
10. [Refresh Config without Restart](docs/10-refresh-config/README.md)
11. [Zipkin & Micrometer](docs/11-zipkin/README.md)
12. [ELK Stack](docs/12-elk/README.md)
