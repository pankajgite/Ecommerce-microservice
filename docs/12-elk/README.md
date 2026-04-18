# ELK Stack

## Why Centralized Logging?
In a microservices environment, applications are distributed across multiple servers or containers. Logging to local files or the console is ineffective because:
*   You would have to SSH into every machine to find logs.
*   Logs from different services (like Order Service and Inventory Service) need to be correlated to understand the full flow of a request.
*   Logs need to be searchable and visualizable for debugging and monitoring.

Centralized logging solves this by aggregating logs from all services into a single, searchable location.

## Elasticsearch, Logstash, Kibana (ELK)
The ELK Stack is the most popular open-source solution for centralized logging.

*   **Elasticsearch:** A distributed, RESTful search and analytics engine. It stores the logs and allows you to search them quickly.
*   **Logstash:** A server-side data processing pipeline. It ingests logs from various sources (your microservices), transforms/parses them (e.g., extracting JSON fields), and sends them to a "stash" like Elasticsearch.
*   **Kibana:** A data visualization dashboard for Elasticsearch. It allows you to view the logs, create charts, and search for specific patterns (like a specific `TraceId`).

## Log Flow
1.  A microservice (e.g., Order Service) generates a log message (e.g., using SLF4J/Logback).
2.  The application is configured to send this log directly to Logstash (usually over TCP) in a structured format (JSON).
3.  Logstash receives the JSON log, processes it (if needed), and indexes it in Elasticsearch.
4.  A developer opens Kibana in their browser, queries Elasticsearch, and visualizes the logs.

```mermaid
flowchart LR
    App[Microservice] -->|JSON Logs over TCP| Logstash
    Logstash -->|Index API| Elasticsearch
    Elasticsearch -->|Queries/Dashboards| Kibana[Kibana UI]
```

## Setup (Spring Boot integration)

To send logs from a Spring Boot application to Logstash, you typically use `logstash-logback-encoder`.

**Dependency (in all microservices):**
```xml
<dependency>
    <groupId>net.logstash.logback</groupId>
    <artifactId>logstash-logback-encoder</artifactId>
    <version>7.4</version> <!-- Use the latest version -->
</dependency>
```

**Configuration (`src/main/resources/logback-spring.xml`):**
Instead of just logging to `ConsoleAppender`, you add a `LogstashTcpSocketAppender`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <include resource="org/springframework/boot/logging/logback/defaults.xml"/>
    
    <springProperty scope="context" name="springAppName" source="spring.application.name"/>

    <appender name="LOGSTASH" class="net.logstash.logback.appender.LogstashTcpSocketAppender">
        <destination>localhost:5000</destination> <!-- Logstash port -->
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
             <!-- Automatically includes TraceId and SpanId from Micrometer! -->
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/> <!-- Still log to console for local dev -->
        <appender-ref ref="LOGSTASH"/>
    </root>
</configuration>
```

## Real Project Usage
In this project, logs from the API Gateway, Order Service, and Inventory Service are all formatted as JSON and sent to Logstash. Because we also use Zipkin (Micrometer), the `TraceId` and `SpanId` are automatically included in these JSON logs.

This is extremely powerful: you can copy a `TraceId` from a Zipkin trace and paste it into Kibana to see *every single log statement* across all microservices that were involved in that specific request.
