# Hotel Reviewer – Spring Cloud Microservices

[![CI](https://github.com/Elton2023/hotel-Reviewr/actions/workflows/ci.yml/badge.svg)](https://github.com/Elton2023/hotel-Reviewr/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-blue)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2021.0-brightgreen)

A microservices backend where users rate and review hotels. Six Spring Boot services cover service discovery,
centralised configuration, an API gateway, inter-service calls with a circuit breaker, and **three different
databases** (MySQL, PostgreSQL, MongoDB), one per service. The whole system starts with one Docker Compose command.

## Architecture

```mermaid
flowchart LR
    client([Client]) --> gw[API Gateway<br/>:8084]

    subgraph infra [Infrastructure]
        reg[Service Registry<br/>Eureka :8761]
        cfg[Config Server<br/>:8085]
    end

    gw -- /users/** --> us[User Service<br/>:8081]
    gw -- /hotels/** --> hs[Hotel Service<br/>:8082]
    gw -- /ratings/** --> rs[Rating Service<br/>:8083]

    us -- Feign + circuit breaker --> rs
    us -- Feign --> hs

    us --- mysql[(MySQL)]
    hs --- pg[(PostgreSQL)]
    rs --- mongo[(MongoDB)]

    gw -. register / discover .-> reg
    us -. register .-> reg
    hs -. register .-> reg
    rs -. register .-> reg
    cfg -. shared config .-> us & hs & rs & gw
```

| Service | Port | Responsibility | Storage |
| --- | --- | --- | --- |
| `service-registry` | 8761 | Eureka server: services register here and find each other by name | – |
| `config-server` | 8085 | Spring Cloud Config: shared settings for all services | files in `config-server/src/main/resources/config` |
| `api-gateway` | 8084 | Spring Cloud Gateway: single entry point, load-balanced routing via Eureka | – |
| `user-service` | 8081 | Users; aggregates each user's ratings and the rated hotels | MySQL |
| `hotel-service` | 8082 | Hotels | PostgreSQL |
| `rating-service` | 8083 | Ratings (1–5) and feedback | MongoDB |

**Fault tolerance:** `GET /users/{id}` calls the Rating and Hotel services through OpenFeign inside a
Resilience4j circuit breaker. If they are down, the user is still returned (with an empty ratings list)
instead of the request failing, and the breaker's state is visible at `/actuator/health`.

## Tech stack

Java 17 · Spring Boot 2.7 · Spring Cloud 2021 (Eureka, Config, Gateway, OpenFeign, Circuit Breaker / Resilience4j) ·
Spring Data JPA & MongoDB · MySQL · PostgreSQL · MongoDB · JUnit 5 · Mockito · MockMvc · Docker Compose · GitHub Actions

## Run it

### With Docker (one command)

```bash
git clone https://github.com/Elton2023/hotel-Reviewr.git
cd hotel-Reviewr
docker compose up --build
```

Give it a minute for services to register, then:

- API gateway: http://localhost:8084
- Eureka dashboard (see registered services): http://localhost:8761

### Try it

```bash
# Create a hotel and a user
curl -X POST localhost:8084/hotels -H "Content-Type: application/json" \
  -d '{"name":"Sea View","location":"Goa","about":"Beachfront hotel"}'
curl -X POST localhost:8084/users -H "Content-Type: application/json" \
  -d '{"name":"Jane","email":"jane@example.com","about":"Traveller"}'

# Rate the hotel (use the ids returned above)
curl -X POST localhost:8084/ratings -H "Content-Type: application/json" \
  -d '{"userId":"<userId>","hotelId":"<hotelId>","rating":5,"feedback":"Great stay"}'

# Get the user with their ratings and hotel details (data from all three services)
curl localhost:8084/users/<userId>
```

### Without Docker

Requires Java 17, MySQL, PostgreSQL and MongoDB running locally (defaults: `root/root`, `postgres/postgres`, no auth).
Start the services in this order, each in its own terminal:

```bash
./mvnw -pl service-registry spring-boot:run
./mvnw -pl config-server spring-boot:run
./mvnw -pl api-gateway spring-boot:run
./mvnw -pl hotel-service spring-boot:run
./mvnw -pl user-service spring-boot:run
./mvnw -pl rating-service spring-boot:run
```

Connection settings can be overridden with environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`,
`MONGO_URI`, `EUREKA_URL`, `CONFIG_SERVER_URL`).

### Tests

```bash
./mvnw verify
```

Service-layer unit tests (Mockito), controller tests (MockMvc), a JPA test on H2, and a circuit-breaker test
that checks the User Service still answers when the Rating Service is down.

## API (through the gateway)

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/users` | Create a user |
| GET | `/users` · `/users/{id}` | List users / get a user **with ratings and hotels** |
| PUT · DELETE | `/users/{id}` | Update / delete a user |
| POST | `/hotels` | Create a hotel |
| GET | `/hotels` · `/hotels/{id}` | List hotels / get one |
| GET | `/staff` | Demo endpoint on the hotel service |
| POST | `/ratings` | Rate a hotel (1–5) |
| GET | `/ratings` · `/ratings/{id}` | List ratings / get one |
| GET | `/ratings/users/{userId}` · `/ratings/hotels/{hotelId}` | Ratings by user / by hotel |
| PUT · DELETE | `/ratings/{id}` | Update / delete a rating |

## Project structure

```
├── service-registry/   Eureka server
├── config-server/      Spring Cloud Config server (+ shared config files)
├── api-gateway/        Spring Cloud Gateway
├── user-service/       Users, Feign clients, circuit breaker (MySQL)
├── hotel-service/      Hotels (PostgreSQL)
├── rating-service/     Ratings (MongoDB)
├── docker-compose.yml  Whole system incl. databases
└── Dockerfile          Shared multi-stage build (MODULE build arg)
```

## Possible next steps

- JWT authentication at the gateway
- Distributed tracing (Micrometer Tracing + Zipkin)
- Asynchronous events between services (Kafka) instead of synchronous calls
