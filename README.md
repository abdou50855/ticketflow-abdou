# TicketFlow — Implémentation Microservices, Sécurité & Spring AI

**Plateforme distribuée de réservation de billets développée par Abderrahmane Lamihi (`abdou50855`).**

Ce document présente l'ensemble des composants, fonctionnalités et architectures réellement implémentés dans ce dépôt, ainsi que le scénario de démonstration de bout en bout.

---

## 1. Architecture du système

```mermaid
flowchart TB
    Client["Angular SPA (4200)"] -->|JWT Bearer| GW["API Gateway (8080)"]
    Client <-->|OAuth2 / OIDC PKCE| KC["Keycloak (8180)"]

    GW --- EUR["Eureka Discovery (8761)"]
    GW --- CFG["Config Server (8888) -> GitHub"]

    GW --> CS["customer-service (8081)"]
    GW --> ES["event-service (8082)"]
    GW --> BS["booking-service (8083)"]
    GW --> PS["payment-service (8084)"]
    GW --> NS["notification-service (8085)"]
    GW --> AI["ai-assistant-service (8086)"]

    BS -->|OpenFeign + Circuit Breaker| ES
    CS <-->|Events Kafka| KFK[("Apache Kafka (9092)")]
    ES <-->|Events Kafka| KFK
    BS <-->|Saga Choreography| KFK
    PS <-->|Payment Events| KFK
    KFK -->|Consume Events| NS

    AI -->|Tool Calling + JWT Relay| GW
    AI -->|ChatClient / Structured Output| LLM["Groq LLM (OpenAI API)"]

    CS --> DB[("MySQL 8 (3307)")]
    ES --> DB
    BS --> DB
    PS --> DB
    NS --> DB
```

---

## 2. Diagramme de classes (Entités métier & DTOs)

```mermaid
classDiagram
    class Customer {
        +Long id
        +String firstName
        +String lastName
        +String email
        +String phone
        +String role
        +Instant createdAt
        +update(...)
    }

    class Event {
        +Long id
        +String title
        +String description
        +String venue
        +LocalDateTime date
        +int capacity
        +double price
        +String organizerUsername
        +isFree() boolean
    }

    class Booking {
        +Long id
        +Long customerId
        +String customerUsername
        +Long eventId
        +String eventTitle
        +int quantity
        +double totalAmount
        +String status
    }

    class Payment {
        +Long id
        +Long bookingId
        +Double amount
        +String status
        +LocalDateTime createdAt
    }

    class Notification {
        +Long id
        +String topic
        +String message
        +String status
        +String targetUsername
        +LocalDateTime sentAt
    }

    class Recommendations {
        +List~Pick~ picks
    }

    Customer "1" --> "*" Booking : réserve
    Event "1" --> "*" Booking : concerne
    Booking "1" --> "0..1" Payment : déclenche (Saga)
    Booking "1" --> "*" Notification : notifie (Kafka)
    Event "*" ..> "1" Recommendations : recommandé par IA
```

---
## 3. Fonctionnalités & Composants implémentés

### Gateway / Eureka Server / Config Server
* **`discovery-server` (`8761`)** : Serveur **Netflix Eureka** assurant l'enregistrement automatique et la découverte dynamique de tous les microservices.
* **`config-server` (`8888`)** : Serveur **Spring Cloud Config** centralisant toutes les propriétés de configuration sur un dépôt GitHub distant.
* **`api-gateway` (`8080`)** : Point d'entrée unique (**Spring Cloud Gateway**) assurant le routage dynamique via Eureka (`lb://...`), la configuration CORS pour Angular, et la validation des tokens JWT **Keycloak** (OAuth2 Resource Server).

### Gestion centralisée des erreurs / Circuit Breaker
* **Gestion centralisée des exceptions (`@RestControllerAdvice`)** : Implémentation de `GlobalExceptionHandler` dans les microservices métiers (notamment `customer-service` et `booking-service`) pour convertir proprement les erreurs techniques et métier en réponses HTTP structurées (`404 Not Found` sur `FeignException.NotFound`, `503 Service Unavailable` sur indisponibilité).
* **Résilience (`Resilience4J`)** : Configuration de **Circuit Breaker** et **Retry** dans `booking-service` pour absorber les pannes des services avals et déclencher automatiquement `CallNotPermittedException` / `RetryableException` sans faire tomber la plateforme.

### Communication synchrone avec OpenFeign
* **`EventClient` (`booking-service` -> `event-service`)** : Client déclaratif `@FeignClient(name = "event-service")` (`GET /api/events/{id}`) permettant à `booking-service` de récupérer en temps réel le titre, le tarif et la gratuité (`isFree()`) d'un événement avant de calculer `totalAmount` et d'enregistrer la réservation.

### Communication asynchrone avec Kafka : Service de notification & Bus événementiel
* **Bus Kafka généralisé (KRaft sur port `9092`/`29092`)** : Intégré à **l'ensemble des microservices métiers** (`customer-service`, `event-service`, `booking-service`, `payment-service`, `notification-service`) via des topics dédiés (`ticketflow.customer.*`, `ticketflow.event.*`, `ticketflow.booking.*`, `ticketflow.payment.*`).
* **`notification-service` (`8085`)** : Écoute les événements publiés sur Kafka, persiste l'historique dans MySQL (`Notification`) et isole les notifications par utilisateur (`targetUsername`) avec rafraîchissement temps réel côté frontend.

### L'idempotence / Pattern Saga
* **Pattern Saga par Chorégraphie (Kafka)** :
    1. `booking-service` crée la réservation en statut `PENDING` et publie `ticketflow.booking.created`.
    2. `payment-service` (`PaymentConsumer`) écoute `ticketflow.booking.created` et enregistre un paiement `PENDING`.
    3. Lors du paiement (`POST /api/payments/pay`), `payment-service` publie soit `ticketflow.payment.succeeded` soit `ticketflow.payment.failed`.
    4. `booking-service` (`BookingEventConsumer`) réagit de façon asynchrone : confirme la réservation (`CONFIRMED` + publication `ticketflow.booking.confirmed`) en cas de succès, ou déclenche la **compensation** (`CANCELLED` + publication `ticketflow.booking.cancelled`) en cas d'échec.
* **Idempotence** :
    * Dans `PaymentService.processBookingPayment(...)` : vérification préalable via `findByBookingId(bookingId)` ; si le paiement est déjà `SUCCEEDED` ou `FAILED`, la méthode retourne immédiatement l'objet existant sans double débit ni republication Kafka.
    * Dans `BookingService` (`confirmBooking` / `cancelBooking`) : vérification d'état (`PENDING` / `CANCELLED`) rendant le traitement des messages Kafka strictement idempotent.

### L'utilisation des DTOs
* Séparation systématique entre les entités JPA (`@Entity`) et les objets exposés sur les APIs REST (`CustomerRequest`, `CustomerResponse`, `EventResponse`, `Recommendations`, etc.) avec validation des entrées et surcharge de constructeurs pour la rétrocompatibilité des tests.

### Front-end avec Angular & Sécurité Keycloak (Effort supplémentaire)
* **Keycloak 26 (`8180`)** : Authentification OAuth2 / OIDC (flux PKCE côté Angular, Resource Server JWT sur la Gateway et tous les microservices) avec contrôle d'accès par rôles (`CUSTOMER`, `ORGANIZER`, `ADMIN`) via `@PreAuthorize` et `SecurityConfig`.
* **`ticketflow-frontend` (`4200`)** : Application SPA complète permettant de naviguer dans le catalogue, créer/gérer des événements (espace `ORGANIZER`), réserver des billets, simuler un paiement (`tok_success` / `tok_declined`), suivre les notifications Kafka en direct et discuter avec l'assistant IA.

### Chatbot AI avec Spring AI
* **`ai-assistant-service` (`8086`)** : Microservice Spring AI connecté à **Groq LLM** (API OpenAI-compatible) et enregistré dans Eureka / Config Server / Gateway.
* **Outils en lecture seule (`@Tool`)** : `searchEvents`, `eventAvailability` et `myBookings` appelant les microservices derrière la Gateway.
* **Propagation sécurisée du JWT (`ToolContext`)** : Transmission du token JWT de l'utilisateur connecté directement aux outils Java sans jamais l'exposer au LLM (garantit l'isolation stricte des réservations de chaque client).
* **Mémoire, Structured Output & Garde-fous** : Mémoire conversationnelle par utilisateur (`MessageWindowChatMemory`) avec bouton/endpoint de réinitialisation (`DELETE /api/assistant/conversation`), recommandations structurées JSON (`POST /api/assistant/recommendations`), rate-limiting (`10 req/min/utilisateur`), protection anti-injection de prompt et devise forcée en **MAD**.

### Conteneurisation avec Docker
* **`infra/docker-compose.yml` & `Dockerfile` multi-stage** : Conteneurisation complète de l'infrastructure (**MySQL 8** sur port `3307`, **Apache Kafka 4.0** KRaft, **Keycloak 26.1**) et des **9 microservices Spring Boot / Spring Cloud** avec health checks.

### Documentation et gestion de version avec Git
* Structuration du dépôt par branches dédiées par étape (`tp1-api-gateway`, `tp2-discovery`, `tp3-config-server`, `tp4-openfeign`, `tp5-circuit-breaker`, `tp6-kafka`, `tp9-keycloak-frontend`, `tp10-spring-ai`), fusionnées proprement dans `main` avec des commits clairs et atomiques.

---

## 4. Scénario de démonstration complet (Impact de chaque composant)

| Étape | Action démontrée | Microservices & Composants sollicités | Résultat attendu |
| :--- | :--- | :--- | :--- |
| **1. Gouvernance** | Ouverture d'Eureka (`8761`), Config Server (`8888`) et Keycloak (`8180`) | `discovery-server`, `config-server`, `keycloak` | Les 9 microservices sont `UP` et configurés depuis GitHub. |
| **2. Création d'événement** | Connexion `karim` (`ORGANIZER`) sur Angular (`4200`) et création d'un événement | `api-gateway`, `event-service`, `kafka`, `notification-service`, MySQL | Validation JWT + rôle `ORGANIZER`, DTO validé, événement persisté et publié sur Kafka (`ticketflow.event.published`). |
| **3. Réservation & OpenFeign** | Connexion `salma` (`CUSTOMER`) et réservation d'un billet payant | `api-gateway`, `booking-service`, `event-service` (OpenFeign), `kafka` | Appel synchrone OpenFeign pour le prix, création de la réservation `PENDING` et publication `ticketflow.booking.created`. |
| **4. Saga nominale & Idempotence** | Validation du paiement (`tok_success`), puis tentative de double paiement | `payment-service`, `booking-service`, `notification-service`, `kafka` | `payment.succeeded` -> réservation passe à `CONFIRMED` + notification Kafka reçue. Le 2ᵉ appel de paiement est ignoré (idempotence). |
| **5. Compensation Saga** | Nouvelle réservation + refus de paiement (`tok_declined`) | `payment-service`, `booking-service`, `notification-service`, `kafka` | `payment.failed` -> `booking-service` compense automatiquement en passant la réservation à `CANCELLED`. |
| **6. Résilience & Erreurs** | Arrêt simulé de `event-service` ou `payment-service` lors d'une requête | `booking-service` (Resilience4J + `GlobalExceptionHandler`) | Ouverture du **Circuit Breaker** et retour d'une erreur `503 Service Unavailable` maîtrisée sans crash. |
| **7. Assistant Spring AI** | Questions dans le widget Angular (*« Quels événements sont disponibles ? »*, *« Quelles sont mes réservations ? »*) | `ai-assistant-service`, `api-gateway`, `event-service`, `booking-service`, Groq LLM | Appel automatique des `@Tool` avec propagation du JWT de `salma`, réponse en MAD et isolation des données. |

---

## 5. Démarrage rapide

### 1. Infrastructure & Microservices (Docker)
```bash
cd infra
# Définir GROQ_API_KEY dans votre environnement local (jamais commité)
docker compose up -d --build
```

### 2. Frontend Angular
```bash
cd ticketflow-frontend
npm install
npm start
```

### 3. Comptes de démonstration (Keycloak realm `ticketflow`)
* **Organisateur** : `karim` / `karim` (`ORGANIZER`)
* **Clients** : `salma` / `salma` (`CUSTOMER`), `youssef` / `youssef` (`CUSTOMER`)
* **Administrateur** : `amina` / `amina` (`ADMIN`)

---

## Auteur
* **Abderrahmane Lamihi** (`abdou50855`)
* *Projet pédagogique initial : Pr. AHAIDOUS Khadija.*
