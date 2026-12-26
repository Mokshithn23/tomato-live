# Tomato Live

Tomato Live is a food delivery backend built with Java and Spring Boot. It manages customer orders, restaurant acceptance, payment verification, rider locations, asynchronous rider dispatch and delivery tracking with an estimated arrival time.

The application assigns ready orders to nearby eligible riders within a configured radius, uses transactional checks to protect rider capacity and prevent duplicate assignments, and exposes REST APIs for customers, restaurants, riders and administrators.

## Technology Stack

| Technology | What it is used for |
| --- | --- |
| Java 21 | Core application and business logic |
| Spring Boot 4.2.1 | Application framework |
| Spring MVC | REST API development |
| Spring Security + JWT | Authentication, roles and resource authorization |
| Spring Data JPA / Hibernate | Database operations and transactions |
| PostgreSQL 16 | Persistent orders, users, payments and assignments |
| Redis 7 | Frequently updated rider locations and geospatial searches |
| RabbitMQ 3-management | Asynchronous order dispatch |
| Flyway | Version-controlled database schema migrations |
| Lombok | Reduces Java boilerplate |
| Maven | Dependency management and application build |
| Docker Compose | Runs PostgreSQL, Redis and RabbitMQ locally |
| Swagger / OpenAPI | Interactive REST API documentation |
| Spring Boot Actuator | Application health checks |
| JUnit and Postman | Unit and API testing |

### How the technologies solve the problem

- **PostgreSQL:** Persists important business records and provides transactions and row locking for concurrent order assignment.
- **Redis:** Processes frequent GPS updates and searches for nearby riders without storing every location ping in PostgreSQL. Riders without a recent ping for 60 seconds are treated as offline.
- **RabbitMQ:** Processes dispatch asynchronously so restaurant status updates do not have to wait for rider selection. The transactional outbox records dispatch events in the database before a background publisher sends them.
- **Spring Security and JWT:** Protect customer, restaurant, rider and admin APIs and enforce resource ownership.
- **Flyway:** Creates and evolves the database schema consistently across environments.
- **REST tracking:** Lets customers poll for the current order status, rider position and approximate ETA, calculated using geographic distance.

## Architecture

The project follows a **modular monolithic architecture** with a layered structure: Controller → Service → Repository → Storage.

```mermaid
flowchart TD
    C[Customer] --> API
    R[Restaurant] --> API
    D[Rider] --> API
    A[Admin] --> API
    P[Payment provider] --> API

    subgraph SB[Spring Boot Application]
        API[REST Controllers] --> SEC[Security and JWT]
        SEC --> S[Business Services]
        S --> O[Order and Payment Modules]
        S --> L[Location and Tracking Modules]
        S --> AD[Admin Module]
        PUB[Outbox Publisher]
        W[Dispatch Worker]
    end

    O --> PG[(PostgreSQL)]
    AD --> PG
    L --> REDIS[(Redis GEO)]
    L --> PG
    PG --> PUB
    PUB --> MQ[[RabbitMQ]]
    MQ --> W
    W --> REDIS
    W --> PG
```

### Order workflow

```mermaid
flowchart LR
    P[PLACED] -->|Payment succeeds; restaurant accepts| A[ACCEPTED]
    A --> R[READY]
    R --> Q[Outbox and RabbitMQ]
    Q --> D[Find nearby rider]
    D --> O[Offer valid for 30 seconds]
    O -->|Rider accepts| AS[Order assigned]
    AS -->|Rider picks up| K[PICKED_UP]
    K --> F[DELIVERED]
    O -->|Expires| D
```

The dispatch worker searches within a 5 km radius, checks rider availability and capacity, and creates a time-limited offer. Accepting an offer assigns the order; pickup and delivery are separate status updates by the assigned rider. The order state machine also controls permitted cancellations.

## Application Structure

```text
tomato-live/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── docker-compose.yml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/tomato/tomato_live/
    │   │   ├── TomatoLiveApplication.java
    │   │   ├── auth/           # JWT, users and authentication
    │   │   ├── customer/
    │   │   ├── restaurant/
    │   │   ├── rider/
    │   │   ├── order/          # Orders and state transitions
    │   │   ├── payment/        # Signed payment webhooks
    │   │   ├── location/       # Redis GEO and rider presence
    │   │   ├── outbox/         # Persistent dispatch events
    │   │   ├── dispatch/       # Rider offers and assignments
    │   │   ├── tracking/       # Delivery tracking and ETA
    │   │   ├── admin/
    │   │   ├── config/
    │   │   └── common/
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/
    └── test/java/
```

Each business module uses controllers, services, DTOs, entities and repositories where required. The tree shows the main modules rather than every class.

## Maven Dependencies

| Dependency / library | Purpose |
| --- | --- |
| `spring-boot-starter-webmvc` | Spring MVC and embedded web server |
| `spring-boot-starter-data-jpa` | JPA and Hibernate |
| `spring-boot-starter-data-redis` | Redis integration |
| Spring Boot AMQP starter | RabbitMQ integration |
| `spring-boot-starter-security` | Spring Security |
| `spring-boot-starter-validation` | Jakarta Bean Validation |
| `spring-boot-starter-actuator` | Health endpoint |
| `org.postgresql:postgresql` | PostgreSQL JDBC driver |
| Flyway and PostgreSQL database module | Database migrations |
| JWT library | JWT generation and verification |
| Springdoc OpenAPI / Swagger UI | API documentation |
| `org.projectlombok:lombok` | Lombok annotations |
| Spring Boot test starters / JUnit | Automated tests |

The exact artifact IDs and versions are managed in `pom.xml`. To view the full dependency tree:

```cmd
.\mvnw.cmd dependency:tree
```

## Database Design

PostgreSQL stores the durable business data. Redis stores the latest rider locations and presence information.

```mermaid
erDiagram
    USERS ||--o| CUSTOMERS : profile
    USERS ||--o| RESTAURANTS : profile
    USERS ||--o| RIDERS : profile
    CUSTOMERS ||--o{ ORDERS : places
    RESTAURANTS ||--o{ ORDERS : prepares
    ORDERS ||--o{ ORDER_ITEMS : contains
    ORDERS ||--o{ ORDER_STATUS_HISTORY : records
    ORDERS ||--o| PAYMENTS : has
    PAYMENTS ||--o{ PAYMENT_EVENTS : receives
    CUSTOMERS ||--o{ IDEMPOTENCY_KEYS : uses
    ORDERS ||--o{ IDEMPOTENCY_KEYS : references
    ORDERS ||--o{ OUTBOX_EVENTS : emits
    ORDERS ||--o{ RIDER_OFFERS : receives
    RIDERS ||--o{ RIDER_OFFERS : receives
    ORDERS ||--o{ RIDER_ASSIGNMENTS : assignment_history
    RIDERS ||--o{ RIDER_ASSIGNMENTS : performs
```

### SQL table creation

The actual PostgreSQL tables are created automatically by the Flyway SQL files in:

```text
src/main/resources/db/migration/
```

To display all the actual table-creation and migration SQL in Windows CMD from the project root:

```cmd
dir src\main\resources\db\migration
for %f in (src\main\resources\db\migration\*.sql) do @type "%f"
```

The following **reference DDL** illustrates the database design and core constraints. It is not an exact copy of the repository's migration files; column names, additional constraints and physical table names may differ. Do not run it on the application database alongside Flyway. Use the project's migrations for the runnable schema.

```sql
CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE customers (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES users(id)
);

CREATE TABLE restaurants (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    name VARCHAR(150) NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE riders (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    capacity INTEGER NOT NULL DEFAULT 2 CHECK (capacity > 0),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE orders (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES customers(id),
    restaurant_id UUID NOT NULL REFERENCES restaurants(id),
    status VARCHAR(20) NOT NULL DEFAULT 'PLACED',
    total NUMERIC(12,2) NOT NULL CHECK (total >= 0),
    delivery_latitude DOUBLE PRECISION NOT NULL,
    delivery_longitude DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accepted_at TIMESTAMPTZ,
    ready_at TIMESTAMPTZ,
    picked_up_at TIMESTAMPTZ,
    delivered_at TIMESTAMPTZ,
    cancelled_at TIMESTAMPTZ,
    cancellation_reason TEXT,
    CHECK (status IN ('PLACED', 'ACCEPTED', 'READY',
                       'PICKED_UP', 'DELIVERED', 'CANCELLED'))
);

CREATE TABLE order_items (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    name VARCHAR(150) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price >= 0)
);

CREATE TABLE order_status_history (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    previous_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    changed_by UUID REFERENCES users(id),
    reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE idempotency_keys (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES customers(id),
    idempotency_key VARCHAR(255) NOT NULL,
    order_id UUID NOT NULL REFERENCES orders(id),
    request_hash VARCHAR(255),
    UNIQUE (customer_id, idempotency_key)
);

CREATE TABLE payments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE REFERENCES orders(id),
    amount NUMERIC(12,2) NOT NULL CHECK (amount >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE payment_events (
    id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payments(id),
    provider_event_id VARCHAR(255) NOT NULL UNIQUE,
    event_type VARCHAR(100) NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE rider_offers (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    rider_id UUID NOT NULL REFERENCES riders(id),
    status VARCHAR(20) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE rider_assignments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    rider_id UUID NOT NULL REFERENCES riders(id),
    status VARCHAR(20) NOT NULL,
    picked_up_at TIMESTAMPTZ,
    delivered_at TIMESTAMPTZ
);

-- Illustrative indexes and active-assignment uniqueness constraint.
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_offers_rider_status ON rider_offers(rider_id, status);
CREATE INDEX idx_assignments_rider_status
    ON rider_assignments(rider_id, status);

CREATE UNIQUE INDEX uq_one_active_assignment_per_order
    ON rider_assignments(order_id)
    WHERE status IN ('ASSIGNED', 'PICKED_UP');
```

The partial unique index illustrates one way to prevent multiple active assignments for an order. Capacity across multiple orders additionally requires a transactional check and appropriate locking.

## Getting Started

### 1. Prerequisites

Install JDK 21 (or a compatible newer JDK), Git and Docker Desktop. Start Docker Desktop first.

The following commands use **Windows Command Prompt (CMD)**.

```cmd
java -version
git --version
docker --version
docker compose version
```

### 2. Clone the repository

Replace YOUR_USERNAME with the repository owner's GitHub username.

```cmd
git clone https://github.com/YOUR_USERNAME/tomato-live.git
cd tomato-live
.\mvnw.cmd -version
```

If the repository is already on your laptop, open its existing folder instead:

```cmd
cd /d D:\Projects\tomato-live
```

### 3. Set environment variables

The public configuration should use environment-variable placeholders for credentials. Set these in the same terminal before starting Docker and Spring Boot. Replace the placeholder values privately with your own credentials.

```cmd
set "DB_USERNAME=your_db_username"
set "DB_PASSWORD=your_db_password"
set "DB_URL=jdbc:postgresql://localhost:5432/tomato_db"
set "REDIS_HOST=localhost"
set "REDIS_PORT=6379"
set "RABBITMQ_HOST=localhost"
set "RABBITMQ_PORT=5672"
set "RABBITMQ_USERNAME=your_rabbitmq_username"
set "RABBITMQ_PASSWORD=your_rabbitmq_password"
set "JWT_SECRET=your_generated_jwt_secret"
set "PAYMENT_WEBHOOK_SECRET=your_webhook_secret"
set "EVAL_ENABLED=false"
set "PORT=8080"
```

Use a strong random JWT key that meets the signing algorithm's key requirements. Enable `EVAL_ENABLED=true` only for controlled evaluation/testing. If the database already exists, use the credentials with which it was initialized. Never commit the real values.

The configuration in `application.yml`, `docker-compose.yml` and `RabbitMqConfig.java` must reference these environment variables. For example:

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/tomato_db}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}

  rabbitmq:
    host: ${RABBITMQ_HOST:localhost}
    port: ${RABBITMQ_PORT:5672}
    username: ${RABBITMQ_USERNAME}
    password: ${RABBITMQ_PASSWORD}

app:
  jwt:
    secret: ${JWT_SECRET}
  payment:
    webhook-secret: ${PAYMENT_WEBHOOK_SECRET}
  eval:
    enabled: ${EVAL_ENABLED:false}
```

Merge the mappings into the existing configuration rather than replacing unrelated application settings. Docker Compose can read a private `.env` file, but environment values must also be made available to the Maven-launched Java process. Add private environment files to `.gitignore`.

### 4. Start Docker infrastructure

```cmd
docker compose up -d
docker compose ps
```

| Container | Image | Local port |
| --- | --- | --- |
| tomato-postgres | postgres:16 | 5432 |
| tomato-redis | redis:7 | 6379 |
| tomato-rabbitmq | rabbitmq:3-management | 5672, 15672 |

### 5. Build and run the application

```cmd
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

Flyway runs the schema migrations on startup. Hibernate validates the database against the entity mappings.

In a second terminal, check the service:

```cmd
curl http://localhost:8080/actuator/health
```

| Service | URL |
| --- | --- |
| Backend | http://localhost:8080 |
| Swagger UI | http://localhost:8080/docs |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Health check | http://localhost:8080/actuator/health |
| RabbitMQ dashboard | http://localhost:15672 |

### 6. Verify PostgreSQL

If using a second terminal, set `DB_USERNAME` there as well.

```cmd
docker exec -it tomato-postgres psql -U "%DB_USERNAME%" -d tomato_db
```

Inside the PostgreSQL prompt:

```sql
\dt
\d orders
\d riders
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
SELECT status, COUNT(*) FROM orders GROUP BY status;
\q
```

Export the **exact live schema DDL**, including all created tables, after Flyway has run:

```cmd
docker exec tomato-postgres pg_dump --schema-only --no-owner --no-privileges -U "%DB_USERNAME%" -d tomato_db > schema.sql
```

### 7. Verify Redis

```cmd
docker exec -it tomato-redis redis-cli
```

Inside redis-cli:

```text
PING
DBSIZE
SCAN 0 MATCH * COUNT 100
QUIT
```

Rider locations are written using Redis GEO operations. A rider sends a ping approximately every five seconds; dispatch searches for recent nearby locations.

### 8. Verify RabbitMQ

```cmd
docker exec tomato-rabbitmq rabbitmq-diagnostics ping
docker exec tomato-rabbitmq rabbitmqctl list_queues name messages consumers
docker exec tomato-rabbitmq rabbitmqctl list_exchanges name type
```

| RabbitMQ resource | Name |
| --- | --- |
| Order exchange | tomato.order.exchange |
| Dispatch queue | tomato.dispatch.queue |
| Routing key | order.ready |
| Dead-letter exchange | tomato.dispatch.dlx |
| Dead-letter queue | tomato.dispatch.dlq |

### 9. Build the executable JAR

Stop the running application using Ctrl+C before running another application instance on port 8080.

```cmd
.\mvnw.cmd clean package
java -jar target\tomato-live-0.0.1-SNAPSHOT.jar
```

### 10. Stop and restart infrastructure

```cmd
docker compose stop
docker compose start
docker compose logs --tail=50
docker compose down
```

Use `docker compose up -d` again after removing containers. The PostgreSQL named volume preserves database data; avoid deleting it unintentionally with `docker compose down -v`.

## REST API Endpoints

Base URL: `http://localhost:8080`

Protected endpoints use:

```http
Authorization: Bearer <jwt-token>
Content-Type: application/json
```

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/orders` | Create order with the Idempotency-Key header |
| GET | `/api/orders/{id}` | Retrieve order details |
| POST | `/api/orders/{id}/status` | Update order status |
| POST | `/api/riders/{id}/location` | Update authenticated rider location |
| GET | `/api/riders/{id}/offers` | List available offers for the rider |
| POST | `/api/riders/{id}/offers/{offerId}/accept` | Accept an order offer |
| POST | `/api/payments/webhook` | Verify and process a signed payment event |
| POST | `/api/eval/actors` | Generate test actors when evaluation mode is enabled |
| GET | `/api/orders/{id}/track` | Intended REST tracking snapshot route |
| GET | `/actuator/health` | Application health |
| GET | `/docs` | Swagger UI |
| GET | `/v3/api-docs` | OpenAPI specification |

The application also includes authentication and admin APIs for querying orders, riders and restaurants and managing rider/restaurant activity. For their exact route paths, the tracking route and all request/response schemas, consult the running OpenAPI specification rather than relying on guessed endpoint names.

```cmd
curl http://localhost:8080/v3/api-docs
```

