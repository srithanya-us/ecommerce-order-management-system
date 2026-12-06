# API Endpoints & Database Setup Guide

## 1. MySQL Database Initialization

Run these commands in MySQL Workbench or MySQL CLI before starting the microservices:

```sql
CREATE DATABASE IF NOT EXISTS ecommerce_customer_db;
CREATE DATABASE IF NOT EXISTS ecommerce_product_db;
CREATE DATABASE IF NOT EXISTS ecommerce_order_db;
CREATE DATABASE IF NOT EXISTS ecommerce_payment_db;
```

---

## 2. REST API Reference (Routed via API Gateway `:8080`)

### Customer Service (`/customer`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/customer` | Register a new customer |
| `GET` | `/customer` | Retrieve all customers |
| `GET` | `/customer/{id}` | Retrieve customer details by ID |

**Sample Request (`POST /customer`):**
```json
{
  "customerName": "Sri Thanya",
  "email": "srithanya@example.com",
  "phone": "9876543210"
}
```

---

### Product Service (`/product`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/product` | Add a new product to inventory |
| `GET` | `/product` | Retrieve all available products |
| `GET` | `/product/{id}` | Retrieve product details by ID |
| `PUT` | `/product/reduce-stock/{id}/{qty}` | Deduct stock upon order creation |

**Sample Request (`POST /product`):**
```json
{
  "productName": "Apple MacBook Air M2",
  "productPrice": 99900,
  "stock": 10
}
```

---

### Order Service (`/order`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/order` | Create a new order (validates customer & stock via OpenFeign) |
| `GET` | `/order` | Retrieve all orders with enriched customer & product names |
| `GET` | `/order/{id}` | Retrieve order details by ID |
| `PUT` | `/order/{id}/status` | Update order status (`CREATED` → `CONFIRMED`) |

**Sample Request (`POST /order`):**
```json
{
  "customerId": 1,
  "productId": 1,
  "quantity": 1
}
```

---

### Payment Service (`/payment`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/payment` | Process payment for an order and confirm it via OpenFeign |
| `GET` | `/payment` | Retrieve all payment records |

**Sample Request (`POST /payment`):**
```json
{
  "orderId": 1,
  "paymentMethod": "UPI"
}
```
