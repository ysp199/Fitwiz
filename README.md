<div align="center">

# FitWiz

### A fitness activity tracker with AI-generated coaching

Record workouts, review your history, and get activity-specific recommendations through a secured Spring Boot microservices backend.

<br />

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![MongoDB](https://img.shields.io/badge/MongoDB-Activity%20%26%20AI-47A248?logo=mongodb&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Users-4169E1?logo=postgresql&logoColor=white)
![Keycloak](https://img.shields.io/badge/Auth-Keycloak-4D4D4D?logo=keycloak&logoColor=white)

</div>

---

## What is FitWiz?

FitWiz is a full-stack fitness application built as a set of Spring Boot services. A user signs in with Keycloak, records an activity in the React app, and receives a personalized AI analysis with improvement ideas, workout suggestions, and safety guidance.

The backend uses service discovery and centralized configuration. Activity analysis runs asynchronously through RabbitMQ, so recording an activity does not wait for the AI response.

## Features

- Keycloak sign-in using OAuth 2.0 Authorization Code with PKCE.
- Create and browse activities across running, walking, cycling, swimming, weight training, yoga, HIIT, cardio, stretching, and other activity types.
- Capture workout start time and supported numeric metrics.
- Generate AI analysis, improvements, suggested workouts, and safety guidance with Gemini.
- Retry failed analyses and poll while a recommendation is being generated.
- Enforce ownership checks for activity and recommendation APIs.
- Retry RabbitMQ listener failures with backoff and route exhausted messages to a dead-letter queue.
- Re-publish activities that remain pending after a message broker publish failure.

## Architecture

```mermaid
flowchart LR
    Browser[React app\nlocalhost:5173] -->|Bearer JWT| Gateway[API Gateway\nlocalhost:8084]
    Keycloak[Keycloak\nlocalhost:8181] -. sign-in .-> Browser
    Gateway --> User[User Service\nlocalhost:8081]
    Gateway --> Activity[Activity Service\nlocalhost:8082]
    Gateway --> AI[AI Service\nlocalhost:8083]
    User --> PostgreSQL[(PostgreSQL)]
    Activity --> ActivityMongo[(MongoDB\nfitwizactivity)]
    Activity -->|fitness.exchange| RabbitMQ[RabbitMQ]
    RabbitMQ --> AI
    AI --> Gemini[Google Gemini API]
    AI --> RecommendationMongo[(MongoDB\nfitwizrecommendations)]
    Activity -. token-authenticated profile lookup .-> User
    AI -. token-authenticated profile and ownership lookup .-> User
    AI -. token-authenticated ownership lookup .-> Activity
    Gateway -. service discovery .-> Eureka[Eureka\nlocalhost:8761]
    User -. service discovery .-> Eureka
    Activity -. service discovery .-> Eureka
    AI -. service discovery .-> Eureka
    Gateway -. configuration .-> Config[Config Server\nlocalhost:8888]
    User -. configuration .-> Config
    Activity -. configuration .-> Config
    AI -. configuration .-> Config
```

The browser calls the Gateway. In this local configuration, User, Activity, and AI Service bind to loopback and are discovered through Eureka. Activity and AI data are stored in separate MongoDB databases; user profiles are stored in PostgreSQL.

## Repository layout

| Directory | Responsibility |
| --- | --- |
| `fitwiz-frontend/` | React, Vite, Material UI, and OAuth login |
| `gateway/` | JWT-protected API entry point, routing, CORS, and Keycloak profile sync |
| `userservice/` | User profiles, Keycloak identity mapping, PostgreSQL, and Flyway migrations |
| `activityservice/` | Activity validation, ownership, MongoDB persistence, and RabbitMQ publishing |
| `aiservice/` | Gemini analysis, recommendation storage, and retry endpoint |
| `eureka/` | Service registry |
| `configserver/` | Central configuration from `src/main/resources/config/` |

## Technology

- **Frontend:** React, Vite, Material UI, Axios, `react-oauth2-code-pkce`
- **Backend:** Java 21, Spring Boot, Spring Cloud Gateway, Spring Security OAuth 2.0 Resource Server
- **Discovery and configuration:** Eureka and Spring Cloud Config
- **Data:** PostgreSQL for user profiles; MongoDB for activities and recommendations; Flyway for relational schema migrations
- **Messaging and AI:** RabbitMQ and Google Gemini API

## Run locally

### Prerequisites

- Java 21 and Maven
- Node.js and npm
- PostgreSQL, MongoDB, and RabbitMQ running locally
- Keycloak running at `http://localhost:8181`
- A Gemini API key and an API URL for a supported `generateContent` model

Default local service addresses are configured in the repository. The database and identity provider must also be configured as described below.

### 1. Configure environment variables

Set these in the environment used to launch the services. Do not commit real credentials.

**PowerShell example:**

```powershell
$env:DB_PASSWORD = "your-postgres-password"
$env:GEMINI_API_KEY = "your-gemini-api-key"
$env:GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/YOUR_MODEL:generateContent"
```

The local configuration expects:

| Service | Local dependency/configuration |
| --- | --- |
| User Service | PostgreSQL database `fitwiz_user_db`, user `postgres`, password from `DB_PASSWORD` |
| Activity Service | MongoDB database `fitwizactivity` |
| AI Service | MongoDB database `fitwizrecommendations`, Gemini URL and key from the environment |
| Activity and AI Services | RabbitMQ at `localhost:5672` (defaults to the local `guest` credentials) |

User Service uses Flyway to create or baseline the PostgreSQL schema and apply migrations at startup.

### 2. Configure Keycloak

Create or import a realm named `fitwiz-oauth2`, then configure a public client matching `fitwiz-frontend/src/authConfig.js`:

- Client ID: `oauth2-pkce-client`
- Enable Standard Flow and require PKCE using `S256`.
- Add `http://localhost:5173/*` as a valid redirect URI.
- Add `http://localhost:5173` as a Web Origin.
- Make sure issued access tokens include `sub` and `email` claims.

The backend validates tokens from `http://localhost:8181/realms/fitwiz-oauth2`.

### 3. Start the backend services

Run each command in a separate terminal from the repository root. Start infrastructure first and allow each service to finish starting before launching the next dependent service.

```powershell
mvn -f eureka/pom.xml spring-boot:run
```

```powershell
mvn -f configserver/pom.xml spring-boot:run
```

```powershell
mvn -f userservice/pom.xml spring-boot:run
```

```powershell
mvn -f activityservice/pom.xml spring-boot:run
```

```powershell
mvn -f aiservice/pom.xml spring-boot:run
```

```powershell
mvn -f gateway/pom.xml spring-boot:run
```

The Gateway is the frontend API entry point at `http://localhost:8084`. Eureka's dashboard is at `http://localhost:8761`.

### 4. Start the frontend

```powershell
cd fitwiz-frontend
npm install
npm run dev
```

Open `http://localhost:5173` and sign in through Keycloak.

## API overview

All browser requests go through `http://localhost:8084/api` and require a valid Keycloak bearer token.

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/users/me` | Get the signed-in user's profile |
| `POST` | `/api/activities` | Create an activity |
| `GET` | `/api/activities` | List the signed-in user's activities |
| `GET` | `/api/activities/{activityId}` | Get an owned activity |
| `GET` | `/api/recommendations/me` | List the signed-in user's recommendations |
| `GET` | `/api/recommendations/activity/{activityId}` | Get an owned activity's recommendation |
| `POST` | `/api/recommendations/activity/{activityId}/retry` | Retry a failed analysis |

Activity creation accepts `type`, positive `duration`, positive `caloriesBurned`, optional `startTime`, and optional allow-listed numeric `additionalMetrics`. The authenticated profile determines the stored user ID; clients cannot choose another user's ID.

## Notes

- The application expects its dependencies and services to run on the local machine. The service addresses are bound to loopback; for container or hosted deployments, configure a private service network and keep internal service ports unpublished.
- RabbitMQ's new activity queue is `activity.queue.v2` and its dead-letter queue is `activity.queue.v2.dlq`. Messages left in a previous `activity.queue` are not consumed by the new listener.
- The frontend template README remains in `fitwiz-frontend/README.md`; this root README is the project overview shown on GitHub.

## License

No license file is currently included. Add a license before reusing or redistributing this project.
