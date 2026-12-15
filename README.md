# TaskFlow

TaskFlow is a task tracker. Tasks are grouped by skills (Java Core, Spring Boot, Databases...)
and you can see the progress for each skill.

It's a learning project: a Spring Boot REST API with a PostgreSQL database. There's also a small
console demo that runs first and shows the same logic in plain Java, without Spring.

## Features

- Three task types: study (chapters), practice (checklist), project (story points)
- Status workflow: `TODO → IN_PROGRESS → IN_REVIEW → DONE`
- Kanban board and a planner that picks the next task to do
- Undo / redo for moving tasks on the board
- Stats: progress per skill, overdue tasks, remaining hours, top tags
- REST API: CRUD for skills and tasks, change status, checklists, reports
- Validation and one error format for all errors
- Database schema managed by Flyway

## Project structure

```
model       plain Java classes (Task, Skill, Tag, ...)
entity      JPA entities for the database
service     business logic: workflow, tags, deadlines, progress, reports
repository  Repository interface + in-memory repo (demo) and Spring Data repos (API)
controller  REST endpoints
dto         request / response objects for the API
mapper      converts entity <-> dto
validation  checks the business rules
board       Kanban board and the "next task" planner
command     undo / redo
factory     builds tasks
strategy    different ways to pick "what's next"
util        shared id generator
exception   custom exceptions + error handler
```

## Tech stack

Java 21 · Maven · Spring Boot · Hibernate · PostgreSQL · Flyway · H2 (tests) · JUnit 5 ·
Mockito · JaCoCo · Docker Compose

## How to run

Easiest way, everything in Docker:

```bash
docker compose up --build
```

The app is on `http://localhost:8080`.

To run it from IntelliJ IDEA instead (only the database runs in Docker):

```bash
docker compose up -d postgres
```

Then run `TaskFlowApplication` with the `dev` profile active. This also loads some demo data.

## REST API

| Method | URL | Description |
|---|---|---|
| GET | `/api/skills` | All skills |
| GET | `/api/skills/{id}` | One skill |
| POST | `/api/skills` | Create a skill (201 + Location) |
| PUT | `/api/skills/{id}` | Update a skill |
| DELETE | `/api/skills/{id}` | Delete a skill without tasks (204) |
| GET | `/api/tasks?status=&skillId=` | Tasks, optionally filtered |
| GET | `/api/tasks/{id}` | One task |
| POST | `/api/tasks` | Create a task (201 + Location) |
| PUT | `/api/tasks/{id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task (204) |
| PATCH | `/api/tasks/{id}/status` | Change status following the workflow |
| POST | `/api/tasks/{id}/checklist` | Add a checklist item |
| PATCH | `/api/tasks/{id}/checklist/{itemId}/done` | Complete a checklist item |
| POST | `/api/tasks/{id}/complete` | Complete the task and its checklist in one transaction |
| GET | `/api/reports/skills-progress` | Progress of every skill |
| GET | `/api/reports/skills/{id}/progress` | Progress of one skill |
| GET | `/api/reports/overdue-count` | Number of overdue tasks |

Errors: 400 validation, 404 not found, 409 conflict (duplicate, forbidden status change, constraint violation).

## Tests

```bash
mvn clean verify
```

Unit tests for the plain-Java model and services, Mockito tests for the REST services,
`@WebMvcTest` for controllers, `@DataJpaTest` for repositories, and a `@SpringBootTest`
integration test for the transaction. JaCoCo checks at least 70% line coverage. Report:
`target/site/jacoco/index.html`.

## Design patterns used

- **Builder** — `TaskSpecification.Builder`: build a task step by step
- **Factory** — `TaskFactory`: creates the right task type
- **Strategy** — `PrioritizationStrategy`: swappable "what's next" rules
- **Singleton** — `IdGenerator`: one shared id counter
- **Command** — `MoveTaskCommand`, `CommandHistory`: undo / redo

## More docs

- [Data structures and algorithms](docs/data-structures.md)

Sorting, searching and the task dependency graph used to live here, but they were moved to a
separate project, [task-algorithms](../task-algorithms).
