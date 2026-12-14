# Architecture & Delivery

## Runtime topology

```mermaid
flowchart LR
  U[Browser] --> V[Vue 3 Workspace]
  V -->|Same-origin REST / Session| C[Spring MVC API]
  C --> A[AccountService]
  C --> E[EstateService]
  C --> H[ResourceHubService]
  A --> M[MyBatis]
  E --> M
  H --> M
  H --> F[External File Storage]
  M --> D[(H2 Demo or Historical MySQL)]
```

The project deliberately uses a modular monolith: its current scope does not justify distributed services. Controllers adapt HTTP to service use cases. Status enums and transactions define allowed domain operations. Mapper SQL handles conditional updates and row locks. Response DTOs avoid serialization of nested account entities.

## Local demo

`docker compose up -d --build --wait` starts the packaged Vue and Spring Boot WAR with a disposable H2 fixture. Docker binds the host port only to 127.0.0.1. The runtime image uses a non-root user and a health check.

## Validation

CI runs TypeScript checking, Vite build, Maven unit/H2 integration tests, browser smoke tests on the packaged WAR, and a Docker Compose startup check. See actual workflow status and downloadable preview artifacts on GitHub.

## Deliberate limits

Original database schema and full legacy JSP compatibility are not acceptance gates. Historical MySQL users must validate field sizes, status constraints, unique indexes, and password migration before reuse. The demo is not production-ready: full CSRF defense for historical endpoints, account lifecycle/rate limiting, centralized audits, upload malware scanning, file cleanup and cross-session revocation remain pending. No actual contract signing or payments.
