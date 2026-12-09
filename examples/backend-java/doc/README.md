# Screenshots

Taken while running the application locally (`./mvnw spring-boot:run`) and sending the requests in
[`requests.http`](requests.http) with the IntelliJ IDEA HTTP Client.

| File | Shows |
|---|---|
| [`01-app-running.png`](01-app-running.png) | Application started locally (Tomcat on port 8080) |
| [`02-gui.png`](02-gui.png) | Web GUI at http://localhost:8080/ (same data as the REST API) |
| [`03-get.png`](03-get.png) | GET /api/tasks → 200 OK |
| [`04-post.png`](04-post.png) | POST /api/tasks → 201 Created + Location header |
| [`05-put.png`](05-put.png) | PUT /api/tasks/2 → 200 OK |
| [`06-delete.png`](06-delete.png) | DELETE /api/tasks/4 → 204 No Content |
| [`07-filter-title.png`](07-filter-title.png) | GET /api/tasks?title=readme → 200 OK (filtering) |
| [`08-filter-category-status.png`](08-filter-category-status.png) | GET /api/tasks?categoryId=1&completed=false → 200 OK |
| [`09-error-404.png`](09-error-404.png) | GET /api/tasks/9999 → 404 Not Found |
| [`10-error-400.png`](10-error-400.png) | POST with empty title → 400 Bad Request |
| [`11-statistics.png`](11-statistics.png) | GET /api/tasks/statistics → 200 OK (teammate's Pull Request) |
