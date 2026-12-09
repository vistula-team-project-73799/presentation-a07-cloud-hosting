# A07 – Cloud Hosting and Backend as a Service

Technical presentation for the **Team Project IT** lecture at Vistula University (advanced track, ≥ 120 minutes).

We build **one task manager application in two architectures** and compare them:

1. **Static frontend + Backend as a Service.** HTML/JavaScript on GitHub Pages calls the Supabase REST API directly. Security is enforced by Row Level Security in PostgreSQL.
2. **Own Java backend + SQL.** A Spring Boot REST API runs on Railway (PaaS) and connects to the same Supabase PostgreSQL database over JDBC and TLS. Security is enforced in the Java API, and secrets live in environment variables.

## Authors and contributions

| Student | Student ID | GitHub | Contribution |
|---|---|---|---|
| Student 73799 | **73799** | [vistula-team-project-73799](https://github.com/vistula-team-project-73799) | Both applications (frontend + Supabase schema/RLS, Spring Boot REST API with validation, error handling and 15 tests), Railway deployment, slides for parts 2–4, code walkthrough and demos |
| Student 72011 | **72011** | [vistula-team-project-72011](https://github.com/vistula-team-project-72011) | Theory part (hosting, cloud models, BaaS, REST, TLS, CORS, authentication, RLS, configuration), statistics page ([PR #1](https://github.com/vistula-team-project-73799/vistula-task-manager-extended/pull/1)) and statistics endpoint ([PR #1](https://github.com/vistula-team-project-73799/First-Java-CRUD-REST/pull/1)), deck review |
| Both | | | Architecture comparison, pull request reviews in both directions, conclusions, recording |

## Links

- GitHub repository: https://github.com/vistula-team-project-73799/presentation-a07-cloud-hosting
- YouTube recording (2:03:42, unlisted): https://www.youtube.com/watch?v=j8Hw2TrX1P4
- PowerPoint (editable, with speaker notes): [presentation.pptx](presentation.pptx) – direct link: https://github.com/vistula-team-project-73799/presentation-a07-cloud-hosting/blob/main/presentation.pptx
- PDF viewing copy: [presentation.pdf](presentation.pdf)
- Hosted demo, architecture 1 (GitHub Pages + Supabase): https://vistula-team-project-73799.github.io/vistula-task-manager-extended/
- Hosted demo, architecture 2 (Spring Boot on Railway): https://task-manager-java-production.up.railway.app
  - API examples: [/api/tasks](https://task-manager-java-production.up.railway.app/api/tasks), [/api/categories](https://task-manager-java-production.up.railway.app/api/categories), [/api/info](https://task-manager-java-production.up.railway.app/api/info)
- Source repositories: [vistula-task-manager-extended](https://github.com/vistula-team-project-73799/vistula-task-manager-extended), [First-Java-CRUD-REST](https://github.com/vistula-team-project-73799/First-Java-CRUD-REST)

## Learning objectives

After the presentation you should be able to explain:

1. **Static vs dynamic hosting.** Why a static site is almost free and fast, and what it cannot do (run code, keep secrets, store shared data).
2. **BaaS vs own backend.** What Supabase generates (PostgreSQL, REST API via PostgREST, auth, storage), and what you take over with Spring Boot.
3. **The security boundary.** Why the browser is never trusted, and why rules belong in RLS policies or in the backend.
4. **Secrets and configuration.** Which keys may be public (publishable key), which must stay on a server (database password, secret key), and how environment variables and Spring profiles deliver them.

## Contents and timestamps

| Part | Topic | Speaker | Slides | Video |
|---|---|---|---|---|
| 0 | Introduction, team, objectives | 73799 | 1–5 | see video |
| 1 | Theory: hosting, cloud models, BaaS, REST, TLS, CORS, authN/authZ, API keys, RLS, configuration | 72011 | 6–24 | see video |
| 2 | Architecture: two request paths, shared schema, comparison of path, secrets, boundary, operations | 73799 | 25–35 | see video |
| 3 | Code and demos: JavaScript + Supabase, Spring Boot layers, validation, errors, JDBC vs REST | 73799 (+72011) | 36–51 | see video |
| 4 | Deployment and testing: GitHub Pages, Railway, Supabase pooler, MockMvc tests, CI | 72011 + 73799 | 52–58 | see video |
| 5 | Conclusions: when to choose which, limitations, lessons, summary | both | 59–64 | see video |

## Repository structure

```
.
├── README.md
├── presentation.pptx              # editable slides with full speaker notes
├── presentation.pdf               # viewing copy
├── .github/workflows/ci.yml       # runs backend tests + frontend checks on every push/PR
├── doc/
│   ├── architecture-1.png         # GitHub Pages + Supabase
│   ├── architecture-2.png         # Spring Boot on Railway + PostgreSQL
│   ├── database-schema.png
│   └── screenshots/               # running apps, every status code, test run, Supabase
└── examples/
    ├── frontend-supabase/         # architecture 1 (HTML/CSS/JS + config.json)
    ├── backend-java/              # architecture 2 (Spring Boot 3.5, Java 17)
    └── database/database.sql      # shared schema, RLS policies, sample data
```

## Application overview

Both architectures implement the same features:

- tasks with title, description, completed flag and a **required category**
- create / list / edit / complete / delete tasks
- create and list categories
- filter by category and by status
- statistics (total, completed, open, per category)

![Architecture 1](doc/architecture-1.png)
![Architecture 2](doc/architecture-2.png)

| | Architecture 1 | Architecture 2 |
|---|---|---|
| Page served by | GitHub Pages (CDN) | Spring Boot on Railway |
| Browser calls | Supabase REST (`/rest/v1/...`), cross-origin | our `/api/...`, same origin |
| HTTP → SQL | PostgREST | Spring Data JPA / Hibernate |
| Credentials in browser | publishable key (public by design) | none |
| Database password | not needed | Railway env variable `DB_PASSWORD` |
| Security boundary | Supabase gateway + RLS | Spring Boot API (`@Valid`, service rules) |
| Cost at our scale | free | Railway Hobby + Supabase free |

## Prerequisites and setup

### 1. Database (Supabase)

1. Create a free project at https://supabase.com.
2. Open **SQL Editor** and run [`examples/database/database.sql`](examples/database/database.sql). It creates `categories` and `tasks` (with `category_id` NOT NULL foreign key), enables RLS, adds policies and sample data.

### 2. Architecture 1 – static frontend

1. In `examples/frontend-supabase/config.json` set `supabaseUrl` and `supabasePublishableKey` (Project Settings → API Keys, the `sb_publishable_...` key). **Never use the secret / service_role key here.**
2. Run locally: `cd examples/frontend-supabase && python3 -m http.server 8000` → http://localhost:8000
3. Deploy: push the folder to a public repository and enable **Settings → Pages → main / root**.

### 3. Architecture 2 – Spring Boot API

Requirements: Java 17+. Maven is included through the wrapper.

```bash
cd examples/backend-java
sh mvnw spring-boot:run          # default profile: H2 in memory + sample data, http://localhost:8080
sh mvnw test                     # 15 MockMvc tests
```

Run against Supabase PostgreSQL. Use the **session pooler** (works over IPv4):

```bash
SPRING_PROFILES_ACTIVE=supabase \
DB_URL='jdbc:postgresql://aws-1-eu-west-1.pooler.supabase.com:5432/postgres?sslmode=require' \
DB_USER='postgres.<project-ref>' \
DB_PASSWORD='<your database password>' \
sh mvnw spring-boot:run
```

Deploy to Railway:

```bash
npm i -g @railway/cli
railway login
railway init          # project: task-manager-java
railway up            # builds with Maven, starts the JAR, injects PORT
railway domain        # public HTTPS URL
```

Then set the variables `SPRING_PROFILES_ACTIVE=supabase`, `DB_URL`, `DB_USER` and `DB_PASSWORD` in the Railway dashboard (service → Variables). The password is **never** committed to Git.

## API and database

Base URL: `/api` (architecture 2). The full request collection, including error cases, is in [`examples/backend-java/doc/requests.http`](examples/backend-java/doc/requests.http).

| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/api/tasks?title=&completed=&categoryId=` | 200 | 400 (bad parameter type) |
| GET | `/api/tasks/{id}` | 200 | 404 |
| POST | `/api/tasks` | 201 + `Location` | 400 (validation, unknown category) |
| PUT | `/api/tasks/{id}` | 200 | 400, 404 |
| DELETE | `/api/tasks/{id}` | 204 | 404 |
| GET | `/api/tasks/statistics` | 200 | |
| GET / POST | `/api/categories` | 200 / 201 | 400 |
| GET | `/api/info` | 200 | |

Example body: `{"title":"Prepare slides","description":"","completed":false,"categoryId":1}`

Every error uses the same JSON shape: `timestamp`, `status`, `error`, `message`, `path`, `fieldErrors`.

Architecture 1 uses the generated Supabase API, for example:

```
GET    /rest/v1/tasks?select=*,categories(name)&category_id=eq.1&completed=eq.false
POST   /rest/v1/tasks                     {"title":"...","category_id":1}
PATCH  /rest/v1/tasks?id=eq.5             {"completed":true}
DELETE /rest/v1/tasks?id=eq.5
Header: apikey: sb_publishable_...
```

![Schema](doc/database-schema.png)

## Verification and deployment

- **Automated tests:** 15 MockMvc tests (task CRUD, 200/201/204/400/404, validation field errors, filters, `/api/info`; categories and statistics are verified manually with `requests.http`). CI runs them on every push and pull request ([workflow](.github/workflows/ci.yml)).
- **Manual verification:** screenshots of every request and status code are in [`doc/screenshots`](doc/screenshots).
- **Same database in both architectures:** create a task on the GitHub Pages app, then open `/api/tasks` on Railway. The task is there too.
- **Deployments:** GitHub Pages (deploy = `git push`), Railway (deploy = `railway up`, variables in dashboard).

| | |
|---|---|
| ![](doc/screenshots/a1-app-local.png) | ![](doc/screenshots/02-gui.png) |
| ![](doc/screenshots/10-error-400.png) | ![](doc/screenshots/a2-tests-passed.png) |

### Known limitations

- No user authentication; the demo RLS policy gives `anon` full CRUD on tasks (categories: read and insert only). The next step is Supabase Auth with a `user_id` column and `auth.uid()` policies.
- The Java backend connects as `postgres`, which bypasses RLS, so the API is the only guard. The next step is a dedicated DB role with minimal rights.
- Tests use H2, not PostgreSQL. The next step is Testcontainers.
- Supabase free projects pause after inactivity, and the JVM has a cold start of a few seconds.

## References

- Supabase documentation – REST API, Row Level Security, API keys, connecting to Postgres: https://supabase.com/docs
- PostgREST API reference: https://docs.postgrest.org
- PostgreSQL – Row Security Policies: https://www.postgresql.org/docs/current/ddl-rowsecurity.html
- Spring Boot reference – externalized configuration and profiles: https://docs.spring.io/spring-boot/reference/features/external-config.html
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- MDN – CORS: https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS
- MDN – HTTP response status codes: https://developer.mozilla.org/en-US/docs/Web/HTTP/Status
- GitHub Pages: https://docs.github.com/pages
- Railway documentation: https://docs.railway.com
- The Twelve-Factor App – Config: https://12factor.net/config
