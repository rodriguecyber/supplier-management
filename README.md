# Supplier Management Module

A Spring Boot 3.x RESTful API for managing suppliers in a Stock Manager system.  
Every operation publishes a Kafka event for full audit and notification coverage.

---

## Tech Stack

| Layer          | Technology                      |
|----------------|----------------------------------|
| Framework      | Spring Boot 3.2.x               |
| Language       | Java 17                         |
| Database       | PostgreSQL 16                   |
| Messaging      | Apache Kafka (via Confluent)    |
| ORM            | JPA / Hibernate                 |
| Security       | Spring Security (HTTP Basic)    |
| API Docs       | Swagger / OpenAPI 3.0           |
| Build          | Maven 3.9                       |
| Containerize   | Docker + Docker Compose         |

---

## Project Structure

```
supplier-management/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/brightcore/suppliermanagement/
    │   │   ├── SupplierManagementApplication.java
    │   │   ├── config/
    │   │   │   ├── KafkaConfig.java
    │   │   │   ├── OpenApiConfig.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller/
    │   │   │   └── SupplierController.java
    │   │   ├── dto/
    │   │   │   └── SupplierDto.java           ← nested: Request, Response, ApiResponse
    │   │   ├── entity/
    │   │   │   └── Supplier.java
    │   │   ├── exception/
    │   │   │   ├── DuplicateEmailException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── SupplierNotFoundException.java
    │   │   ├── kafka/
    │   │   │   ├── SupplierEvent.java
    │   │   │   └── SupplierKafkaProducer.java
    │   │   ├── repository/
    │   │   │   └── SupplierRepository.java
    │   │   └── service/
    │   │       ├── SupplierService.java
    │   │       └── impl/
    │   │           └── SupplierServiceImpl.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/brightcore/suppliermanagement/
            └── service/
                └── SupplierServiceImplTest.java
```

---

## API Endpoints

| Method   | Route                              | Description                    |
|----------|------------------------------------|--------------------------------|
| `POST`   | `/api/v1/suppliers/add`            | Create a new supplier          |
| `PUT`    | `/api/v1/suppliers/update/{id}`    | Update an existing supplier    |
| `GET`    | `/api/v1/suppliers/{id}`           | Get supplier by ID             |
| `DELETE` | `/api/v1/suppliers/delete/{id}`    | Delete a supplier              |

All endpoints are secured with HTTP Basic Auth. Swagger UI is accessible without auth.

---

## Running with Docker (Recommended)

### Prerequisites
- Docker ≥ 24.x
- Docker Compose ≥ 2.x

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/rodriguecyber/supplier-management.git
cd supplier-management

# 2. Build and start all services
docker compose up --build

# 3. Verify everything is running
docker compose ps
```

The following services will start:

| Service     | Port   | Description              |
|-------------|--------|--------------------------|
| `app`       | 8080   | Spring Boot application  |
| `postgres`  | 5432   | PostgreSQL database      |
| `kafka`     | 9092   | Apache Kafka broker      |
| `zookeeper` | 2181   | Kafka dependency         |

### Stop services
```bash
docker compose down          # stop containers
docker compose down -v       # stop + remove volumes
```

---

## Running Locally (Without Docker)

### Prerequisites
- Java 17+
- Maven 3.9+
- PostgreSQL running on `localhost:5432`
- Kafka running on `localhost:9092`

### 1. Create the PostgreSQL database

```sql
CREATE DATABASE supplier_db;
```

### 2. Configure application.properties

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/supplier_db
spring.datasource.username=YOUR_PG_USER
spring.datasource.password=YOUR_PG_PASSWORD
spring.kafka.bootstrap-servers=localhost:9092
```

### 3. Run the application

```bash
mvn spring-boot:run
```

---

## Authentication

All supplier endpoints use HTTP Basic Authentication.

| Username | Password   | Role  |
|----------|------------|-------|
| `admin`  | `admin123` | ADMIN |
| `user`   | `user123`  | USER  |

---

## API Documentation

Once the app is running, open:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

Click **Authorize** in Swagger UI and enter credentials to test the endpoints.

---

## Kafka Events

Every API operation publishes a `SupplierEvent` to the `supplier-events` topic.

| Operation | Event Type           |
|-----------|----------------------|
| POST add  | `SUPPLIER_CREATED`   |
| PUT update| `SUPPLIER_UPDATED`   |
| GET       | `SUPPLIER_FETCHED`   |
| DELETE    | `SUPPLIER_DELETED`   |

Each event includes: `eventId`, `eventType`, `supplierId`, `supplierName`,  
`supplierEmail`, `performedBy`, `timestamp`, `message`.

---

## Running Tests

```bash
mvn test
```

---

## Sample Request / Response

### Create Supplier
```http
POST /api/v1/suppliers/add
Authorization: Basic admin admin123
Content-Type: application/json

{
  "name": "Acme Corp",
  "email": "acme@example.com",
  "phone": "+250780000001",
  "address": "KG 123 St, Kigali",
  "contactPerson": "Alice",
  "status": "ACTIVE"
}
```

```json
{
  "success": true,
  "message": "Supplier created successfully",
  "data": {
    "id": 1,
    "name": "Acme Corp",
    "email": "acme@example.com",
    "phone": "+250780000001",
    "address": "KG 123 St, Kigali",
    "contactPerson": "Alice",
    "status": "ACTIVE",
    "createdAt": "2026-05-06T10:00:00",
    "updatedAt": "2026-05-06T10:00:00"
  }
}
```

---

## Implementation Notes

- **Layered architecture** strictly followed: Controller → Service → Repository.
- **Kafka events are async** (non-blocking `CompletableFuture`) — a Kafka failure never breaks the API response.
- **Email uniqueness** is enforced at both the service layer and database level.
- **`@Transactional`** is used on all write operations; read operations use `readOnly = true`.
- **Supplier status defaults to `ACTIVE`** if not provided in the request.
- **Security** uses in-memory users for simplicity; swap to JWT + database users for production.
