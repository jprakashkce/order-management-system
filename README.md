<div align="center">

# 🛒 Order Management System

### A microservices architecture built with Spring Boot

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Cloud](https://img.shields.io/badge/Spring_Cloud-2025.1.2-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-47A248?style=for-the-badge&logo=mongodb&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

Service discovery • API Gateway routing • JWT authentication • Role-based authorization • Inter-service communication

> 📚 **Version 1** · A learning project for exploring microservices

[Architecture](#architecture) •
[Services](#services) •
[Tech Stack](#tech-stack) •
[Features](#features) •
[API](#api) •
[Setup](#setup)

</div>

---

<a id="architecture"></a>

## 🏗️ Architecture

```mermaid
flowchart TD
    A([👤 Client]) -->|HTTP| B{{"🚪 API Gateway :8080<br/>JWT validation"}}

    B -->|"/api/auth/**"| C["🔐 Auth Service :8083"]
    B -->|"/api/orders/**"| D["📦 Order Service :8081"]
    B -->|"/api/inventory/** (ADMIN)"| E["🏬 Inventory Service :8082"]

    D -->|OpenFeign| E

    C --> F[(MySQL - Users)]
    D --> G[(MySQL - Orders)]
    E --> H[(MongoDB - Inventory)]

    classDef client fill:#E3F2FD,stroke:#1E88E5,color:#0D47A1
    classDef gateway fill:#FFF3E0,stroke:#FB8C00,color:#E65100
    classDef service fill:#E8F5E9,stroke:#43A047,color:#1B5E20
    classDef db fill:#F3E5F5,stroke:#8E24AA,color:#4A148C

    class A client
    class B gateway
    class C,D,E service
    class F,G,H db
```

🧭 **Eureka Server (`8761`):** the API Gateway and the Auth, Order and Inventory services register with it. The Gateway and OpenFeign use it to locate service instances.

<a id="services"></a>

## 🧩 Microservices

| Service | Port | Responsibility | Database |
|:--|:--:|:--|:--:|
| 🚪 **API Gateway** | `8080` | Request routing and JWT validation | — |
| 🧭 **Eureka Server** | `8761` | Service discovery and registration | — |
| 🔐 **Auth Service** | `8083` | User registration, login and JWT generation | MySQL |
| 📦 **Order Service** | `8081` | Order management and inventory communication | MySQL |
| 🏬 **Inventory Service** | `8082` | Inventory management and stock updates | MongoDB |

> [!NOTE]
> Each business service manages its own database.

<a id="tech-stack"></a>

## ⚙️ Tech Stack

| Category | Technology |
|:--|:--|
| **Language** | Java 17 |
| **Framework** | Spring Boot 4.1.0 |
| **Cloud** | Spring Cloud 2025.1.2 |
| **Security** | Spring Security, JWT |
| **Service Discovery** | Netflix Eureka |
| **API Gateway** | Spring Cloud Gateway Server WebMVC |
| **Communication** | Spring Cloud OpenFeign |
| **Databases** | MySQL, MongoDB |
| **Build Tool** | Maven |

<a id="features"></a>

## ✨ Features

| Area | Highlights |
|:--|:--|
| 🏛️ **Architecture** | Microservices, centralized routing through API Gateway, Eureka registration and discovery |
| 🔐 **Security** | User registration and login, JWT authentication, role-based authorization |
| 📦 **Orders** | Create, retrieve and delete orders, custom business exception handling |
| 🏬 **Inventory** | Create, retrieve and delete items |
| 🔄 **Integration** | Availability check during order creation, automatic stock reduction |

## 🔄 Inter-Service Communication

The **Order Service** communicates with the **Inventory Service** using **Spring Cloud OpenFeign**. This keeps each service independent of the other's database.

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant G as API Gateway
    participant O as Order Service
    participant I as Inventory Service

    Client->>G: POST /api/orders (JWT)
    G->>G: Validate JWT
    G->>O: Forward request
    O->>I: Get item by product ID (OpenFeign)
    I-->>O: Item details
    alt Item found and stock sufficient
        O->>I: Reduce stock (OpenFeign)
        I-->>O: Updated item
        O->>O: Save order
        O-->>G: Created order
    else Item not found or stock insufficient
        O-->>G: 404 Not Found or 409 Conflict
    end
    G-->>Client: Response
```

<a id="api"></a>

## 📡 API Endpoints

All three main service APIs are exposed through the API Gateway.

**Base URL:** `http://localhost:8080`

<details open>
<summary><b>🔐 Authentication (Auth Service)</b></summary>
<br>

| Method | Endpoint | Description |
|:--:|:--|:--|
| 🟢 `POST` | `/api/auth/register` | Register a new user |
| 🟢 `POST` | `/api/auth/login` | Authenticate a user and generate JWT |

Registration assigns the `USER` role by default.

</details>

<details open>
<summary><b>👤 User (Auth Service)</b></summary>
<br>

| Method | Endpoint | Description |
|:--:|:--|:--|
| 🔵 `GET` | `/api/user/info` | Retrieve authenticated user details |

> [!WARNING]
> This endpoint is currently exposed only by the Auth Service: `http://localhost:8083/api/user/info`. A Gateway route needs to be configured before accessing it through the Gateway.

</details>

<details open>
<summary><b>📦 Orders (Order Service)</b></summary>
<br>

| Method | Endpoint | Description |
|:--:|:--|:--|
| 🔵 `GET` | `/api/orders` | Retrieve all orders |
| 🔵 `GET` | `/api/orders/{id}` | Retrieve an order by ID |
| 🟢 `POST` | `/api/orders` | Create an order |
| 🔴 `DELETE` | `/api/orders/{id}` | Delete an order |

</details>

<details open>
<summary><b>🏬 Inventory (Inventory Service)</b></summary>
<br>

| Method | Endpoint | Description |
|:--:|:--|:--|
| 🔵 `GET` | `/api/inventory` | Retrieve all inventory items |
| 🔵 `GET` | `/api/inventory/{id}` | Retrieve an inventory item by ID |
| 🟢 `POST` | `/api/inventory` | Create an inventory item |
| 🔴 `DELETE` | `/api/inventory/{id}` | Delete an inventory item |
| 🟠 `PUT` | `/api/inventory/{id}/reduceStock?quantity={quantity}` | Reduce inventory stock |

</details>

> [!NOTE]
> Through the Gateway, register and login are public, `/api/inventory/**` requires the `ADMIN` role, and other requests require a valid JWT.

<a id="setup"></a>

## 🚀 Getting Started

### 📋 Prerequisites

- Java 17
- Maven
- MySQL
- MongoDB
- Git

### 🔧 Configuration

The application uses externalized configuration for sensitive credentials. Set these environment variables:

| Variable | Purpose |
|:--|:--|
| `MYSQLDB_URL` | Auth Service MySQL connection URL |
| `MYSQLDB_USERNAME` | Order Service MySQL username |
| `MYSQLDB_PASSWORD` | Order Service MySQL password |
| `JWT_SECRET` | Shared JWT signing secret |

The Auth Service reads only `MYSQLDB_URL`, so include its database credentials in that URL. The Order Service connects to `jdbc:mysql://localhost:3306/orderservice`, and the Inventory Service to `mongodb://localhost:27017/inventorySystem`.

> [!IMPORTANT]
> Never commit actual database credentials, JWT secrets, or `.env` files to GitHub.

### ▶️ Running the Application

Ensure the databases and environment variables are configured, then start the services in this order:

| Step | Service | Port |
|:--:|:--|:--:|
| 1️⃣ | Eureka Server | `8761` |
| 2️⃣ | Auth Service | `8083` |
| 3️⃣ | Inventory Service | `8082` |
| 4️⃣ | Order Service | `8081` |
| 5️⃣ | API Gateway | `8080` |

Each service is an independent Maven project. Run this from its directory:

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

📊 Once the services are running, open the Eureka dashboard at **http://localhost:8761**

---

<div align="center">

## 👨‍💻 Author

**Jayaprakash**

[![GitHub](https://img.shields.io/badge/GitHub-jprakashkce-181717?style=for-the-badge&logo=github)](https://github.com/jprakashkce)

⭐ **If you found this project useful, consider giving it a star!** ⭐

</div>
