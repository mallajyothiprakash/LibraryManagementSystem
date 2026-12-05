# 📚 Library Management System

A full-stack Library Management System built with **Java 17, Spring Boot 3.5.4, Spring Data JPA, MySQL 8.4, React, TypeScript, Vite, Docker Compose, and Jenkins**. It provides a responsive operations workspace for catalog management, memberships, circulation, and paginated reporting.

## Executive Summary

The application uses a React single-page frontend served by Nginx and a layered Spring Boot REST backend. MySQL stores books, members, and loan history under Flyway migrations. Docker Compose runs `mysql`, `library-app`, and `frontend`; Jenkins automates Maven compilation/testing/packaging, image builds, deployment, and health checks.

```text
Browser → React / Nginx → Spring Boot REST API → Service → JPA Repository → MySQL
                                      ↑
                              Jenkins CI/CD
```

## Key Features

- Full book CRUD operations
- Search by title or author
- Server-side pagination, sorting, and filtering
- Member directory and validated member registration
- Relational checkout and return history
- Fourteen-day due date for new loans
- Optimistic locking for book updates and serialized checkout/return operations
- Duplicate title + author protection
- Jakarta validation for title and author
- Centralized exception handling
- Live dashboard metrics, circulation activity, and collection health
- Responsive React UI with loading states, notifications, and accessible forms
- MySQL persistence with Spring Data JPA/Hibernate
- Dockerized backend and Nginx frontend
- Docker Compose orchestration and MySQL health check
- Jenkins CI/CD with Docker and Compose support
- JUnit 5 + Mockito service tests

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.5.4 |
| REST | Spring Web |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL 8.4 |
| Validation | Jakarta Bean Validation |
| Frontend | React 19, TypeScript, Vite 8 |
| UI | Custom responsive design system |
| Icons | Lucide React |
| Client state | TanStack Query |
| Build | Maven |
| Tests | JUnit 5, Mockito |
| Containers | Docker |
| Orchestration | Docker Compose |
| Web server | Nginx Alpine |
| CI/CD | Jenkins |
| VCS | Git / GitHub |

![Java 17](https://img.shields.io/badge/Java-17-orange?logo=openjdk) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.4-brightgreen?logo=springboot) ![MySQL](https://img.shields.io/badge/MySQL-8.4-blue?logo=mysql) ![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?logo=docker) ![Jenkins](https://img.shields.io/badge/Jenkins-CI%2FCD-D24939?logo=jenkins) ![React](https://img.shields.io/badge/React-TypeScript-149eca?logo=react)

## Architecture

### Repository Structure

```text
LibraryManagementSystem/
├── frontend/
│   ├── src/App.tsx
│   ├── src/api.ts
│   ├── src/styles.css
│   ├── package.json
│   ├── vite.config.ts
│   ├── index.html
│   ├── Dockerfile
│   ├── nginx.conf
│   └── .dockerignore
├── jenkins/
│   └── Dockerfile
├── screenshots/
├── src/
│   ├── main/java/com/library/
│   │   ├── config/DataLoader.java
│   │   ├── config/WebConfig.java
│   │   ├── controller/{Book,Member,Loan,Dashboard}Controller.java
│   │   ├── entity/{Book,Member,Loan}.java
│   │   ├── exception/BookNotFoundException.java
│   │   ├── exception/GlobalExceptionHandler.java
│   │   ├── repository/BookRepository.java
│   │   ├── service/BookService.java
│   │   └── LibraryManagementSystemApplication.java
│   ├── main/resources/db/migration/
│   ├── main/resources/application.properties
│   └── test/java/com/library/service/BookServiceTest.java
├── Dockerfile
├── docker-compose.yml
├── Jenkinsfile
├── pom.xml
├── README.md
└── intern PROJECT REPORT.docx
```

### Backend Responsibilities

| Component | Responsibility |
|---|---|
| `BookController` | HTTP/REST endpoints under `/api/books` |
| `BookService` | Catalog business rules and book DTO mapping |
| `CirculationService` | Transactional checkout and return workflows |
| `BookRepository` | Search, pagination, locking, and catalog access |
| `Book`, `Member`, `Loan` | Relational catalog and lending model |
| `BookNotFoundException` | Missing-book domain exception |
| `GlobalExceptionHandler` | Maps selected exceptions to HTTP responses |
| `DataLoader` | Seeds Clean Code and Effective Java when absent |
| `WebConfig` | Development CORS configuration |

## Data Model

The `Book`, `Member`, and `Loan` entities map to their corresponding Flyway-managed tables. A loan preserves checkout and return history while the book stores its current availability state.

The `Book` entity maps to the `books` table:

| Field | Type | Description |
|---|---|---|
| `id` | `int` | Auto-generated primary key |
| `title` | `String` | Required title |
| `author` | `String` | Required author |
| `status` | `String` | `Available` or `Issued` |
| `borrowerName` | `String` | Current borrower |
| `issueDate` | `LocalDate` | Issue date |
| `dueDate` | `LocalDate` | Fourteen days after checkout |
| `returnDate` | `LocalDate` | Return date |

New books default to `Available`.

## Quickstart

### Prerequisites

For local execution: **Java 17+, Maven, MySQL 8.x, Git, and a modern browser**. For the containerized setup: **Docker Desktop with Docker Compose**.

### Recommended: Docker Compose

From the repository root:

```bash
git clone https://github.com/mallajyothiprakash/LibraryManagementSystem
cd LibraryManagementSystem
docker compose up --build -d
docker compose ps
```

Before starting Compose, create a local environment file from the template and replace the sample passwords:

```bash
cp .env.example .env
```

Open:

- Frontend: `http://localhost/`
- Backend API: `http://localhost:8081/api/books`
- Backend health: `http://localhost:8081/actuator/health`
- MySQL: `localhost:3306`

Logs:

```bash
docker compose logs -f library-app
docker compose logs -f frontend
docker compose logs -f mysql
```

Stop:

```bash
docker compose down
```

Remove containers **and database volume**:

```bash
docker compose down -v
```

> `down -v` removes the persistent `mysql-data` volume and therefore deletes its stored database data.

### Local Backend + Frontend

Create the database:

```sql
CREATE DATABASE librarydb;
```

Local backend execution requires `DB_USERNAME` and `DB_PASSWORD` environment variables. For Compose, set them in the ignored `.env` file; `.env.example` shows the required names.

Build/test/run:

```bash
mvn clean package
mvn test
mvn spring-boot:run
```

Backend runs at `http://localhost:8081`.

For the React development server (the Vite proxy forwards `/api` to the backend on port 8081):

```bash
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`.

> Docker Compose is preferred for the complete application because it supplies the MySQL service and uses the Compose hostname `mysql` for backend-to-database communication.

## Configuration

Current Spring Boot settings include:

```properties
server.port=8081
spring.datasource.url=jdbc:mysql://localhost:3306/librarydb
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

Docker Compose overrides the datasource URL for the backend with:

```text
jdbc:mysql://mysql:3306/librarydb
```

## REST API Reference

Base URL:

```text
http://localhost:8081/api/books
```

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/books` | Search, filter, sort, and page books |
| `GET` | `/api/books/{id}` | Get one book |
| `POST` | `/api/books` | Add a book |
| `PUT` | `/api/books/{id}` | Update a book |
| `DELETE` | `/api/books/{id}` | Delete a book |
| `PUT` | `/api/books/issue/{id}?borrowerName={name}` | Issue a book |
| `PUT` | `/api/books/return/{id}` | Return a book |

The list endpoint returns a Spring `Page` with `content`, `totalElements`, `totalPages`, and the current page metadata. Query parameters include `page` (zero-based), `size` (maximum 100), `sort` (for example `title,asc`), `search` (title or author), and `status`.

### Get all books

```bash
curl 'http://localhost:8081/api/books?page=0&size=5&sort=title,asc&search=java'
```

### Get one book

```bash
curl http://localhost:8081/api/books/1
```

A missing book raises `BookNotFoundException` and is handled as HTTP `404`.

### Add a book

```bash
curl -X POST http://localhost:8081/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Effective Java","author":"Joshua Bloch"}'
```

A missing status becomes `Available`. A duplicate title + author is rejected.

### Update a book

```bash
curl -X PUT http://localhost:8081/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code - Updated","author":"Robert C. Martin"}'
```

### Delete a book

```bash
curl -X DELETE http://localhost:8081/api/books/1
```

Successful deletion returns `Book deleted successfully.`

### Issue a book

```bash
curl -X PUT "http://localhost:8081/api/books/issue/1?borrowerName=Jyothi"
```

The service sets `status=Issued`, stores the borrower, sets `issueDate` to today, sets `dueDate` to today + 14 days, and clears `returnDate`. An already issued book is rejected. Checkout also creates a member record and loan history entry.

### Return a book

```bash
curl -X PUT http://localhost:8081/api/books/return/1
```

The service sets `status=Available` and `returnDate` to today.

## Frontend Modules

- `src/App.tsx` — routes, navigation, dashboards, catalog, members, and lending workflows
- `src/api.ts` — typed API client and request error handling
- `src/main.tsx` — React entry point and TanStack Query setup
- `src/styles.css` — responsive interface styling
- `nginx.conf` — static asset serving and reverse proxy for `/api`

## Testing

`BookServiceTest` uses JUnit 5 and Mockito and covers retrieval, missing-book handling, creation, duplicate detection, update, deletion, issuing, duplicate issuance prevention, and returning.

```bash
mvn test
mvn clean package
```

## Docker Details

### Backend image

The root `Dockerfile` uses `eclipse-temurin:17-jre`, copies `target/LibraryManagementSystem-1.0-SNAPSHOT.jar` to `app.jar`, exposes `8081`, and starts it with `java -jar app.jar`.

```bash
mvn clean package
docker build -t librarymanagementsystem-library-app .
```

### Frontend image

`frontend/Dockerfile` builds the React app with Node, copies the production bundle into Nginx, and exposes port `80`.

```bash
docker build -t librarymanagementsystem-frontend ./frontend
```

### Compose topology

```text
mysql (3306)
   │ healthcheck
   ▼
library-app (8081)
   │
   ▼
frontend (80)
```

MySQL uses the persistent `mysql-data` volume. The backend depends on MySQL being healthy before startup.

## Jenkins CI/CD

The repository contains a `Jenkinsfile` with this workflow:

```text
Checkout
   ↓
Build (mvn clean compile)
   ↓
Test (mvn test)
   ↓
Package (mvn clean package -DskipTests)
   ↓
Build backend Docker image
   ↓
Build frontend Docker image
   ↓
Deploy with Docker Compose
   ↓
Health Check
```

The health check uses `curl` against `http://host.docker.internal:8081/actuator/health` and `http://host.docker.internal/` from the Jenkins environment and prints Compose status/container logs when a check fails.

The custom `jenkins/Dockerfile` starts from `jenkins/jenkins:lts-jdk17` and installs Docker CLI, Maven, curl, and Docker Compose v5.4.0. For the Dockerized Jenkins setup to control the host Docker daemon, the Jenkins container is run with `/var/run/docker.sock` mounted. The local setup used by this project runs Jenkins as a Docker container.

## Troubleshooting

### Maven says there is no POM

Run Maven from the checked-out repository workspace containing `pom.xml`:

```bash
pwd
ls
mvn clean compile
```

### Docker build cannot find the JAR

The backend Dockerfile expects:

```text
target/LibraryManagementSystem-1.0-SNAPSHOT.jar
```

Run:

```bash
mvn clean package
ls -l target/*.jar
docker build -t librarymanagementsystem-library-app .
```

### Jenkins cannot access Docker

Verify inside Jenkins:

```bash
docker exec jenkins-server docker ps
docker exec jenkins-server docker compose version
```

If Docker permission errors occur, verify that the Jenkins container has `/var/run/docker.sock` mounted and that the container user can access it. The current local setup uses `--user root` when running Jenkins.

### Jenkins says `not in a git directory`

This can occur when Jenkins' cached Pipeline SCM workspace/script state is corrupted. Clear the affected Jenkins workspace/cache and rerun the job after confirming the repository URL and Jenkinsfile configuration.

## Security and Production Notes

This is primarily a learning/demo project. Before production use:

- Move database credentials to environment variables/secrets management.
- Do not use the MySQL `root` account for the application.
- Restrict CORS. The controller currently allows `*`, while `WebConfig` also contains development origins.
- Add authentication and authorization, such as Spring Security and librarian/admin/user roles.
- Standardize API error responses.
- Prefer Flyway/Liquibase over `ddl-auto=update` for controlled schema migrations.
- Add stronger validation and business rules.
- Treat a mounted Docker socket in Jenkins as a high-privilege capability.
- Add integration tests and production monitoring.

## Development Workflow

```bash
git checkout -b feature/your-feature
mvn test
mvn clean package
docker compose up --build -d
git add .
git commit -m "feat: describe your change"
git push origin feature/your-feature
```

## Future Improvements

- Authentication and role-based authorization
- User/Borrower entities
- ISBN and categories
- Advanced filtering/sorting
- Server-side pagination
- Overdue detection and fines
- Borrowing history
- Integration tests and Testcontainers
- Flyway/Liquibase migrations
- Environment-based secrets
- Structured logging/monitoring
- CI quality gates and versioned Docker images

## Project Team

- **Malla Jyothi Prakash**
- **Salapu Rohit**
- **Salla Vamsi Ram**

B.Tech Computer Science & Engineering, Lovely Professional University.

## Additional Documentation

The repository also includes `intern PROJECT REPORT.docx` and project screenshots under `screenshots/`.

## License

No explicit open-source license is currently included in the repository. Add a `LICENSE` file if the project is intended for public reuse.

---

**Project flow:** Java → Spring Boot → REST API → JPA/Hibernate → MySQL → Docker → Docker Compose → Jenkins → Nginx/React frontend.
