# TaskFlow

TaskFlow is a task tracker that groups learning tasks by skills (Java Core, Spring Boot, Databases, ...)
and shows the progress of every skill. It is a learning project: one Maven module with a Spring Boot
REST API backed by PostgreSQL, plus a small plain-Java console demo of the same domain rules.

## Features

- Three task types with their own progress logic: study (chapters), practice (checklist), project (story points)
- Workflow `TODO → IN_PROGRESS → IN_REVIEW → DONE` with validated transitions
- Kanban board, "what to do next" planner with switchable strategies, undo / redo
- Statistics: progress per skill, overdue tasks, remaining hours, top tags
- REST API: CRUD for skills and tasks, status changes, checklists, reports
- Validation and a single error format (RFC 9457 Problem Details)
- PostgreSQL schema managed by Flyway migrations

## Architecture

One module, packages grouped by layer:

```
model       plain Java domain classes (Task, Skill, Tag, ...), used by the console demo
entity      JPA entities for the REST API (TaskEntity, SkillEntity, ...)
service     business logic: workflow, tags, deadlines, progress, reports (service/progress)
repository  Repository<T, ID> + in-memory repo for the demo; Spring Data repos for the API
controller  REST endpoints
dto         request / response records for the REST API
mapper      entity <-> dto conversion
validation  TaskValidator (business rules)
board       Kanban board, "next task" planner
command     undo / redo of board moves
factory     TaskFactory, TaskSpecification builder
strategy    pluggable "what to do next" ordering rules + the Comparators they are built from
util        IdGenerator (shared id sequence)
exception   error types + the REST error handler
```

`TaskStatusService` and `TaskTagService` are plain classes with no Spring dependency, but are also
annotated `@Service` so the REST layer can inject them as beans. The REST API's `TaskService`
(database-backed) and the demo's `InMemoryTaskService` (in-memory) do the same kind of job for two
different storages, which is why they have different names.

## Tech stack

Java 21 · Maven · Spring Boot 3.5 (Web, Data JPA, Validation) · Hibernate · PostgreSQL 16 · Flyway ·
H2 (tests) · JUnit 5 · Mockito · JaCoCo · Docker Compose

## How to run

```bash
docker compose up -d                 # PostgreSQL on localhost:5432
mvn clean install                    # build and run all tests
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Or in IntelliJ IDEA: run `TaskFlowApplication` with the active profile `dev`.
The `dev` profile loads demo data (`db/seed/R__seed_data.sql`).

Console demo of the plain-Java domain model: run `com.taskflow.TaskFlowApp`.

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

## Tests and coverage

```bash
mvn clean verify
```

Unit tests for the plain-Java model and services, Mockito tests for the REST services, `@WebMvcTest` for
controllers, `@DataJpaTest` for repositories and a `@SpringBootTest` integration test for the transaction.
JaCoCo fails the build below 70% line coverage; report: `target/site/jacoco/index.html`.

## Design patterns

- **Builder** — `TaskSpecification.Builder`: readable creation of tasks with many optional fields
- **Factory** — `TaskFactory`: creates the right `BaseTask` subclass for a `TaskType`
- **Strategy** — `PrioritizationStrategy`: interchangeable ordering rules for `NextTaskPlanner`
- **Singleton** — `IdGenerator`: one shared id sequence for the whole application
- **Command** — `MoveTaskCommand` and `CommandHistory`: undo / redo of board moves

## Documentation

- [Data structures and algorithms](docs/data-structures.md)
- [SOLID and design patterns](docs/design.md)
- [Evidence for the learning goals](docs/evidence.md)

Sorting, searching and the task dependency graph (merge sort, binary search, Kahn's topological sort)
used to live here, but were never actually called by the web application — only exercised by their own
tests. They were moved to a separate practice project, [task-algorithms](../task-algorithms), which has
no dependency on this one.
