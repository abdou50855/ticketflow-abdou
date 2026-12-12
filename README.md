# TicketFlow

**A hands-on reference project for learning Spring Cloud and microservices, built around a real-world ticket booking platform.**

TicketFlow is an open-source educational project that takes you from
"what is a microservice?" to building resilient, event-driven, observable
distributed systems with the Spring ecosystem.

Instead of yet another e-commerce demo, it tackles problems that naturally
require distributed-systems patterns: limited seat inventory, concurrent
bookings, unreliable payment providers, and asynchronous notifications.

## What you will learn

- **Service discovery & routing**: Eureka and Spring Cloud Gateway
- **Centralized configuration**: Spring Cloud Config with dynamic refresh
- **Inter-service communication**: declarative REST clients with OpenFeign
- **Resilience**: circuit breaker, retry, timeout, bulkhead and fallbacks (Resilience4J)
- **Event-driven architecture**: asynchronous messaging with Apache Kafka
- **Distributed transactions**: Saga pattern, idempotency, database-per-service (MySQL)
- **Frontend integration**: Angular SPA with tabbed navigation and real-time status updates
- **Containerization**: Docker and Docker Compose
- **AI integration** *(later)*: natural-language search and RAG assistant with Spring AI

## Architecture

| Module | Role | Key technology | Status |
|---|---|---|---|
| `customer-service` | Customer profiles (CRUD) | Spring Web, JPA, MySQL, Kafka | Done |
| `api-gateway` | Single entry point, routing, rate limiting | Spring Cloud Gateway | Done |
| `discovery-server` | Service registry | Eureka | Done |
| `event-service` | Events and seats catalog | Spring Web, JPA, MySQL, Kafka | Done |
| `config-server` | Centralized configuration | Spring Cloud Config | Done |
| `booking-service` | Booking and seat locking | OpenFeign, Resilience4J, MySQL, Kafka | Done |
| `payment-service` | Simulated payment provider (idempotent) | Spring Web, JPA, MySQL, Kafka | Done |
| `notification-service` | Confirmation emails/SMS | Spring Web, JPA, MySQL, Kafka | Done |
| `ticketflow-frontend` | User interface (Customers, Events, Bookings) | Angular, TypeScript | Done |
| `ai-assistant-service` | Natural-language search, recommendations | Spring AI | Later |

## Roadmap

Each step has a Git tag and a lesson in `docs/lessons/`.

| Tag | Content | Status |
|---|---|---|
| `step-00-setup` | Parent POM, repo structure, CI | Done |
| `step-01-customer-service` | First business service | Done |
| `step-02-gateway-static` | Gateway with static routes | Done |
| `step-03-discovery` | Eureka + load-balanced routing | Done |
| `step-04-event-service` | Second business service | Done |
| `step-05-config` | Config Server | Done |
| `step-06-booking-feign` | booking-service + OpenFeign | Done |
| `step-07-resilience` | Resilience4J (Circuit Breaker, Retry, Fallback) | Done |
| `step-08-kafka` | Events (`payment-service` + `notification-service`) | Done |
| `step-09-saga` | Choreography Saga, idempotency & MySQL persistence | In Progress |
| `step-10-security` | Keycloak (customer-service integration) | Planned |
| `step-11-observability` | Tracing and metrics | Planned |
| `step-12-ai` | Spring AI | Later |

To follow a lesson, check out its tag: `git checkout step-01-customer-service`.

## Tech stack

Java 21 · Spring Boot 4 · Spring Cloud 2025.1 · Resilience4J · Apache Kafka ·
MySQL 8 · Angular · Docker / Docker Compose · Spring AI (later)

## Repository structure

    ticketflow/
    ├── docs/                # lessons, ADRs, templates
    ├── infra/               # docker-compose and infrastructure config
    ├── services/            # one folder per microservice, each with its own README
    └── ticketflow-frontend/ # Angular web application

Every module is independently runnable and testable, and documents itself in
its own `README.md`.

## Getting started

Prerequisites: JDK 21, Maven (or the included wrapper), Node.js, Docker.

    git clone https://github.com
    cd ticketflow-abdou
    mvn clean verify

## Who is this for?

Java developers who know Spring Boot basics and want to move into
microservices, and anyone preparing for backend or architecture interviews.

## License

To be defined (MIT recommended for an educational project).

## Author & Contributors

- **Base project**: **AHAIDOUS Khadija** | [GitHub](https://github.com/kahaidous) · [LinkedIn](https://www.linkedin.com/in/khadijaahaidous)
- **Implementation & Extensions**: **Abdou** | [GitHub](https://github.com)
