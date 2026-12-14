# E-Commerce Order Management System

A microservices-based E-Commerce Order Management System built using **Java 21, Spring Boot, Spring Cloud, MySQL, OpenFeign, Eureka and API Gateway**.

The application manages customers, products, orders and payments through independent services. Each business service owns its own database and communicates with other services through REST APIs.

---

## Project Overview

The application follows this order-management flow:

1. Select a customer.
2. Select a product and quantity.
3. Order Service validates the customer through Customer Service.
4. Order Service retrieves product information and validates stock through Product Service.
5. The total order amount is calculated.
6. The order is created with `CREATED` status.
7. Payment is processed through Payment Service.
8. After successful payment, the order status changes to `CONFIRMED`.

The project also includes a demo Operations Portal served through the API Gateway for selecting customers and products, creating orders, monitoring live inventory stock, tracking active orders and processing payments.

---

## System Architecture

```mermaid
flowchart TD
    Client["Operations Portal / Postman"] --> Gateway["API Gateway :8080"]

    Gateway --> Eureka["Eureka Server :8761"]

    Gateway --> Customer["Customer Service :8081"]
    Gateway --> Product["Product Service :8082"]
    Gateway --> Order["Order Service :8083"]
    Gateway --> Payment["Payment Service :8084"]

    Order -->|OpenFeign| Customer
    Order -->|OpenFeign| Product
    Payment -->|OpenFeign| Order

    Customer --> CustomerDB[("Customer DB")]
    Product --> ProductDB[("Product DB")]
    Order --> OrderDB[("Order DB")]
    Payment --> PaymentDB[("Payment DB")]
```

---

## Microservices

| Service | Port | Responsibility |
------------------------------------------
| `discovery-server` | 8761 | Eureka service registration and discovery |
| `api-gateway` | 8080 | Routes requests and hosts the Operations Portal |
| `customer-service` | 8081 | Customer management and validation |
| `product-service` | 8082 | Product catalogue, pricing and atomic  stock management |
| `order-service` | 8083 | Order creation, validation, total calculation and status lifecycle |
| `payment-service` | 8084 | Simulated payment processing, duplicate prevention and order confirmation |

---

## Tech Stack

- **Backend:** Java 21, Spring Boot, Spring Web, Spring Data JPA, Hibernate
- **Microservices:** Spring Cloud OpenFeign, Spring Cloud Eureka, Spring Cloud Gateway
- **Communication:** REST APIs, HTTP, JSON
- **Database:** MySQL 8, Database-per-Service
- **Validation & Error Handling:** Jakarta Bean Validation, Global Exception Handling, ResponseEntity
- **Testing:** JUnit 5, Mockito, Postman
- **Build & Version Control:** Maven, Git, GitHub
- **Development:** Eclipse

---

## Key Features

- Independent Customer, Product, Order and Payment services
- Database-per-Service architecture
- RESTful CRUD APIs with DTO-based responses (`CustomerDTO`, `ProductDTO`, `OrderDTO`, `PaymentDTO`)
- OpenFeign inter-service communication with downstream failure handling
- Eureka service discovery and centralized routing through API Gateway
- Customer and product validation before order creation
- Real-time product stock validation and automatic stock deduction upon order creation
- Minimum quantity validation (`>= 1`) and automatic order-total calculation
- Enum-enforced order lifecycle (`CREATED` → `CONFIRMED` / `CANCELLED`) and payment lifecycle (`PENDING` → `SUCCESS` / `FAILED`)
- Duplicate payment prevention per order
- Global exception handling and Jakarta Bean Validation
- JUnit 5 and Mockito unit tests across all four business services
- Operations Portal for order creation, live stock tracking and payment settlement

---

## Inter-Service Communication

```text
Order Service
   ├── OpenFeign → Customer Service
   └── OpenFeign → Product Service (fetch product + reduce stock)

Payment Service
   └── OpenFeign → Order Service (fetch order + update order status)

```

Each service owns its own database. Services retrieve and update information in other services through REST APIs instead of directly accessing their databases.

---

## Operations Portal

The Operations Portal includes:

- Demo staff login screen (frontend demonstration only).
- Customer dropdown populated from Customer Service(`customerId` + `customerName`)
- Product dropdown populated from Product Service(`productId`, price, and live available stock)
- Live product inventory table (`Product Name`, `Unit Price`, and `Available Stock`)
- Order creation and active-order monitoring
- Order-status tracking (`CREATED` → `CONFIRMED`)
- One-click payment settlement


### Login Portal

![OMS Login Portal](screenshots/login-portal.png)

### Order Management Dashboard

![OMS Dashboard](screenshots/oms-dashboard.png)

### Eureka Service Discovery

![Eureka Dashboard](screenshots/eureka-discovery.png)

---

## Testing


The REST APIs were tested end-to-end using Postman and the Operations Portal.

Service-layer business logic is verified using **JUnit 5 and Mockito** across all four business services:

- **`CustomerServiceTest`:** Saving, retrieving, DTO mapping, deletion, and missing-customer exception handling
- **`ProductServiceTest`:** Saving, DTO mapping with stock, stock deduction, insufficient-stock rejection, and invalid quantity validation
- **`OrderServiceTest`:** Order creation, total-price calculation, stock reduction call verification, negative quantity rejection, missing customer handling, and invalid status transition rejection
- **`PaymentServiceTest`:** Simulated payment processing, order confirmation trigger, duplicate-payment rejection, missing-order handling, and already-confirmed order rejection

Run unit tests with:

```bash
# Customer Service
cd customer-service/customer-service
mvn test

# Product Service
cd ../../product-service/product_service
mvn test

# Order Service
cd ../../order-service/order-service
mvn test

# Payment Service
cd ../../payment-service/payment_service
mvn test
```

### Successful Order Creation

![Order Created](screenshots/postman-order-created.png)

### Validation Error

![Validation Error](screenshots/postman-validation-error.png)

---

## Running the Project

### Requirements

- Java 21
- Maven
- MySQL 8
- Git

### Clone the Repository

```bash
git clone https://github.com/srithanya-us/ecommerce-order-management-system.git
cd ecommerce-order-management-system
```

### Configure MySQL & Environment Variables

Create the four MySQL databases:

```sql
CREATE DATABASE ecommerce_customer_db;
CREATE DATABASE ecommerce_product_db;
CREATE DATABASE ecommerce_order_db;
CREATE DATABASE ecommerce_payment_db;
```

Set your local database credentials via environment variables (`DB_USERNAME` and `DB_PASSWORD`) in your OS or IDE Run Configurations—no hardcoded database passwords are stored in `application.properties`.


### Start the Applications

```text
1. discovery-server
2. customer-service
3. product-service
4. order-service
5. payment-service
6. api-gateway
```

### Access

Eureka Dashboard:

```text
http://localhost:8761
```

Operations Portal:

```text
http://localhost:8080
```

---

## Project Structure

```text
ECommerce_Order_Management_System/
│
├── api-gateway/
├── customer-service/
├── discovery-server/
├── documentation/
├── order-service/
├── payment-service/
├── product-service/
├── screenshots/
├── .gitignore
└── README.md
```

---

## Future Improvements

- Spring Security and JWT-based authentication.
- Docker and Docker Compose for containerization.
- GitHub Actions for CI/CD automation.
- Resilience4j for fault tolerance.
- Centralized configuration management.
- Cloud deployment (AWS / Azure).

---

## Author

**Sri Thanya**

Java / Spring Boot full stack Developer

GitHub: https://github.com/srithanya-us
