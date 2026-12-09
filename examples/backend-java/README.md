# First Java CRUD – REST API Extension

**Student ID:** 73799
**Course:** Team Project – IT, Vistula University

A Spring Boot application that manages **tasks** and their **categories** and exposes full CRUD
functionality through a JSON REST API. The assignment allows using another entity instead of
customers; here the entity is `Task` (with a related `Category`), and every customer endpoint has
an equivalent task endpoint.

The same data is available through:
- the **REST API** (`/api/...`), tested with IntelliJ HTTP Client / curl / Postman, and
- a small **web GUI** at `http://localhost:8080/`, which calls the same REST API.

## Technologies

- Java 17+, Spring Boot 3.5 (Spring Web, Spring Data JPA, Bean Validation)
- H2 in-memory database (default, nothing to install)
- Optional PostgreSQL / Supabase profile
- JUnit 5 + MockMvc for automated API tests
- Maven (wrapper included: `./mvnw`)

## How to run

Requirements: **JDK 17 or newer** (`java -version`). Maven does not need to be installed.

```bash
git clone https://github.com/vistula-team-project-73799/First-Java-CRUD-REST.git
cd First-Java-CRUD-REST
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Then open:
- GUI: http://localhost:8080/
- API: http://localhost:8080/api/tasks
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:tasksdb`, user `sa`, empty password)

Sample categories (University, Work, Personal) and four sample tasks are loaded from
`src/main/resources/data.sql` on every start. The H2 database is in memory, so data resets on restart.

Run the automated tests:

```bash
./mvnw test
```

### Optional: PostgreSQL (Supabase)

The tables must already exist (`categories`, `tasks` with `category_id` foreign key). Credentials are
passed as environment variables and are **never** committed:

```bash
SPRING_PROFILES_ACTIVE=supabase \
DB_URL="jdbc:postgresql://<pooler-host>:5432/postgres?sslmode=require" \
DB_USER="postgres.<project-ref>" \
DB_PASSWORD="<database password>" \
./mvnw spring-boot:run
```

## Architecture

```
HTTP request
   │
   ▼
Controller   (controller/)  – HTTP: URL mapping, @Valid, status codes
   │
   ▼
Service      (service/)     – business logic: filtering, checking that a category exists
   │
   ▼
Repository   (repository/)  – Spring Data JPA, generated SQL
   │
   ▼
Database     (H2 or PostgreSQL)
```

- `model/` – JPA entities `Task` and `Category` (many tasks → one category, column `category_id`)
- `dto/` – request/response records; entities are never returned directly
- `exception/GlobalExceptionHandler` – turns exceptions into JSON errors with the right status code

## API endpoints

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/tasks` | All tasks | 200 | |
| GET | `/api/tasks/{id}` | One task | 200 | 404, 400 (id not a number) |
| POST | `/api/tasks` | Create a task | 201 + `Location` | 400 |
| PUT | `/api/tasks/{id}` | Replace a task | 200 | 400, 404 |
| DELETE | `/api/tasks/{id}` | Delete a task | 204 | 404 |
| GET | `/api/tasks?title=readme` | Filter by title (case-insensitive, "contains") | 200 | |
| GET | `/api/tasks?completed=false` | Filter by status | 200 | |
| GET | `/api/tasks?categoryId=1` | Filter by category | 200 | |
| GET | `/api/categories` | All categories | 200 | |
| GET | `/api/categories/{id}` | One category | 200 | 404 |
| POST | `/api/categories` | Create a category | 201 | 400 |
| GET | `/api/info` | Student ID, application name, version (no authentication) | 200 | |
| GET | `/api/tasks/statistics` | `totalTasks` + `contributorStudentId` – implemented by my teammate (72011) via Pull Request | 200 | |

Filters can be combined: `/api/tasks?categoryId=1&completed=false`.

Equivalent of the required customer endpoints: `/api/customers` → `/api/tasks`,
`/api/customers?name=John` → `/api/tasks?title=readme`.

### Task JSON

Request (POST / PUT):
```json
{ "title": "Write README", "description": "Document the API", "completed": false, "categoryId": 1 }
```
`title` is required (max 200 characters). `categoryId` is required and must exist (every task belongs to one category).

Response:
```json
{ "id": 2, "title": "Write README", "description": "Document the API",
  "completed": false, "categoryId": 1, "categoryName": "University" }
```

Error response (same shape for every error):
```json
{ "timestamp": "2026-12-04T10:00:00Z", "status": 404, "error": "Not Found",
  "message": "Task 9999 not found", "path": "/api/tasks/9999", "fieldErrors": {} }
```

## Example requests (curl)

```bash
curl http://localhost:8080/api/tasks
curl http://localhost:8080/api/tasks/1
curl -i -X POST http://localhost:8080/api/tasks -H "Content-Type: application/json" \
     -d '{"title":"Prepare presentation","completed":false,"categoryId":1}'
curl -X PUT http://localhost:8080/api/tasks/2 -H "Content-Type: application/json" \
     -d '{"title":"Write README (updated)","completed":true,"categoryId":1}'
curl -i -X DELETE http://localhost:8080/api/tasks/4
curl "http://localhost:8080/api/tasks?title=readme"
curl -i http://localhost:8080/api/tasks/9999           # 404
curl http://localhost:8080/api/info
```

All requests are also in [`doc/requests.http`](doc/requests.http) (IntelliJ IDEA HTTP Client).

## Testing

- Automated: `./mvnw test` runs `TaskApiTest` (15 tests: CRUD, filters, 400/404 errors, `/api/info`).
- Manual: `doc/requests.http`; screenshots are in [`doc/`](doc/).

## Team collaboration

Teammate: student **72011** ([vistula-team-project-72011](https://github.com/vistula-team-project-72011)).

| Merged Pull Request | Description |
|---|---|
| [vistula-team-project-73799/First-Java-CRUD-REST#1](https://github.com/vistula-team-project-73799/First-Java-CRUD-REST/pull/1) | Teammate (72011) added `GET /api/tasks/statistics` to this repository; reviewed, tested locally and merged by me |
| [vistula-team-project-72011/First-Java-CRUD-REST#1](https://github.com/vistula-team-project-72011/First-Java-CRUD-REST/pull/1) | I (73799) added the equivalent `GET /api/customers/statistics` to my teammate's repository |

Statistics endpoint response (calculated with `taskRepository.count()`, not hardcoded):

```json
{ "totalTasks": 4, "contributorStudentId": "72011" }
```

Screenshot: [`doc/11-statistics.png`](doc/11-statistics.png)
