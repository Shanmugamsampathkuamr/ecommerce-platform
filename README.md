# E-Commerce Microservices Platform

A full-stack e-commerce platform built with Java Spring Boot microservices and a React frontend.

## Architecture

```
Frontend (React + Vite)  →  API Gateway (Spring Cloud Gateway)  →  Microservices
                                                                     │
                            ┌───────────────────────────────────────┼────────────────────────┐
                            ▼                                       ▼                        ▼
                     User Service    Product Service    Order Service    Payment Service
                     (Port 8081)     (Port 8082)        (Port 8083)      (Port 8084)
                                                                                              
                     Inventory Service   Notification Service   Eureka Server
                     (Port 8085)         (Port 8086)            (Port 8761)
```

### Services

| Service | Port | Description |
|---------|------|-------------|
| **Frontend** | 3000 | React + TypeScript + Tailwind CSS |
| **API Gateway** | 8080 | Spring Cloud Gateway, JWT auth, routing |
| **Eureka Server** | 8761 | Service discovery & registration |
| **User Service** | 8081 | Registration, login, profiles |
| **Product Service** | 8082 | Product catalog with Redis caching |
| **Order Service** | 8083 | Order management & processing |
| **Payment Service** | 8084 | Payment processing via Kafka |
| **Inventory Service** | 8085 | Stock management, async updates |
| **Notification Service** | 8086 | Email notifications via Kafka |

### Infrastructure

- **PostgreSQL** — 7 databases (one per service)
- **Redis** — Product caching
- **Kafka** — 3-broker cluster (KRaft mode) for async messaging
- **Kafka UI** — Browser-based Kafka management (port 8090)

## Tech Stack

### Backend
- Java 17, Spring Boot 3.x, Spring Cloud
- Spring Data JPA, PostgreSQL
- Spring Cloud Gateway, Eureka
- Apache Kafka
- Redis (Spring Cache)
- Resilience4j (Circuit Breaker)

### Frontend
- React 18, TypeScript
- Vite, Tailwind CSS
- Zustand (state management)
- React Router v6
- Axios, React Hot Toast

## Prerequisites

- Java 17+
- Node.js 18+
- Docker & Docker Compose
- Maven 3.8+

## Quick Start

### 1. Clone and setup

```bash
git clone https://github.com/Shanmugamsampathkuamr/ecommerce-platform.git
cd ecommerce-platform
```

### 2. Start infrastructure

```bash
docker compose up -d postgres-db redis
```

Or start everything with Docker:

```bash
docker compose up -d
```

### 3. Build services

```bash
cd eureka-server && mvn package -DskipTests && cd ..
cd api-gateway && mvn package -DskipTests && cd ..
# repeat for all services...
```

### 4. Start services (order matters)

```bash
# Start Eureka first
java -jar eureka-server/target/eureka-server-1.0.0.jar

# Then API Gateway and other services
java -jar api-gateway/target/api-gateway-1.0.0.jar
```

### 5. Start frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:3000

## Environment Variables

Copy `.env.example` to `.env` and configure:

```env
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=your-super-secret-key-min-32-chars-long
GMAIL_USERNAME=
GMAIL_APP_PASSWORD=
```

## API Routes

All routes go through the API Gateway at `http://localhost:8080/api/`:

| Route | Service |
|-------|---------|
| `POST /api/auth/register` | User registration |
| `POST /api/auth/login` | User login |
| `GET /api/products` | List products |
| `GET /api/products/{id}` | Product details |
| `POST /api/orders` | Create order |
| `GET /api/orders` | User orders |
| `POST /api/payments` | Process payment |
| `GET /api/inventory` | Inventory status |

## Frontend Pages

| Page | Route |
|------|-------|
| Home | `/` |
| Products | `/products` |
| Product Detail | `/products/:id` |
| Cart | `/cart` |
| Checkout | `/checkout` |
| Orders | `/orders` |
| Order Detail | `/orders/:id` |
| Profile | `/profile` |
| Login | `/login` |
| Register | `/register` |
| Admin Dashboard | `/admin` |
| Admin Products | `/admin/products` |
| Admin Inventory | `/admin/inventory` |

## License

MIT
