# Inventory / E-commerce System Setup

## Overview

This project consists of two primary domain services:
1.  **Order Service:** Handles customer orders.
2.  **Inventory Service:** Manages product stock.

When a customer places an order, the Order Service communicates with the Inventory Service to check if the product is available and then reduces the stock level.

## Entity Explanation

### Order Service

**`Order` Entity:**
*   `id` (Long): Primary key.
*   `orderStatus` (Enum): Tracks the order state (e.g., PENDING, COMPLETED, CANCELLED).

**`OrderItem` Entity:**
*   `id` (Long): Primary key.
*   `productId` (Long): Links to the product being ordered.
*   `quantity` (Integer): The amount ordered.
*   `order` (Order): A ManyToOne relationship back to the Order entity.

### Inventory Service

**`Inventory` Entity:**
*   `id` (Long): Primary key.
*   `skuCode` (String): A unique identifier for a specific product.
*   `stock` (Integer): The current quantity available in the warehouse.

## Inter-Service Flow

```mermaid
sequenceDiagram
    participant User
    participant OrderService
    participant InventoryService

    User->>OrderService: POST /orders (Create Order)
    OrderService->>InventoryService: GET /inventory (Check Stock)
    InventoryService-->>OrderService: 200 OK (Stock Available)
    
    alt Stock is Available
        OrderService->>InventoryService: POST /inventory/reduce (Reduce Stock)
        InventoryService-->>OrderService: 200 OK (Stock Reduced)
        OrderService-->>User: 200 OK (Order Created Successfully)
    else Stock is Not Available
        OrderService-->>User: 400 Bad Request (Insufficient Stock)
    end
```

## How It's Implemented

1.  A user sends a request to the Order Service to create an order.
2.  The Order Service uses an **OpenFeign client** to communicate with the Inventory Service over HTTP.
3.  The Order Service first checks if there is enough stock for the requested items.
4.  If stock is sufficient, it proceeds to reduce the stock and save the order in its database.
5.  If not, the process fails early, and an error is returned to the user.
