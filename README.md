# TaskFlow

TaskFlow is a task tracker that groups learning tasks by skills (Java Core, Spring Boot, Databases, ...)
and shows the progress of every skill. It is a learning project with two modules:
a plain Java core with the domain logic, and a Spring Boot REST API with PostgreSQL.

## Features

- Three task types with their own progress logic: study (chapters), practice (checklist), project (Jira ticket, story points)
- Workflow `TODO → IN_PROGRESS → IN_REVIEW → DONE` with validated transitions
- Kanban board, "what to do next" planner with switchable strategies, undo / redo
- Statistics: progress per skill, overdue tasks, remaining hours, top tags
- REST API: CRUD for skills and tasks, status changes, checklists, reports
- Validation and a single error format (RFC 9457 Problem Details)
- PostgreSQL schema managed by Flyway migrations

## Architecture

| Module | Contents | Depends on |
|---|---|---|
| `taskflow-core` | Domain model, services, data structures, algorithms, design patterns. Plain Java, no frameworks | — |
| `taskflow-api` | Spring Boot application: JPA entities, repositories, services, REST controllers, Flyway migrations | `taskflow-core` (enums, workflow rules, tag normalization) |

```
taskflow-core: model · service · service/progress · validation · repository · board · command
               algorithm · factory · strategy · util · exception
taskflow-api:  entity · repository · service · dto · mapper · controller · exception · config
```

## Tech stack

Java 21 · Maven · Spring Boot 3.5 (Web, Data JPA, Validation) · Hibernate · PostgreSQL 16 · Flyway ·
H2 (tests) · JUnit 5 · Mockito · JaCoCo · Docker Compose

## How to run

```bash
docker compose up -d                 # PostgreSQL on localhost:5432
mvn clean install                    # build both modules and run all tests
mvn -pl taskflow-api spring-boot:run -Dspring-boot.run.profiles=dev
```

Or in IntelliJ IDEA: run `TaskflowApiApplication` with the active profile `dev`.
The `dev` profile loads demo data (`db/seed/R__seed_data.sql`).

Console demo of the core module: run `com.taskflow.core.TaskFlowApp`.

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

Unit tests for the core, Mockito tests for services, `@WebMvcTest` for controllers, `@DataJpaTest` for repositories
and a `@SpringBootTest` integration test for the transaction. JaCoCo fails the build below 70% line coverage;
reports: `taskflow-core/target/site/jacoco/index.html` and `taskflow-api/target/site/jacoco/index.html`.

## Design patterns

- **Builder** — `TaskSpec.Builder`: readable creation of tasks with many optional fields
- **Factory** — `TaskFactory`: creates the right `BaseTask` subclass for a `TaskType`
- **Strategy** — `PrioritizationStrategy`: interchangeable ordering rules for `NextTaskPlanner`
- **Singleton** — `IdGenerator`: one shared id sequence for the whole application
- **Command** — `MoveTaskCommand` and `CommandHistory`: undo / redo of board moves

## Documentation

- [Data structures and algorithms](docs/data-structures.md)
- [SOLID and design patterns](docs/design.md)
- [NoSQL storage types](docs/nosql.md)
- [SQL practice](docs/sql/queries.sql), [tags and checklist queries](docs/sql/queries-tags-checklist.sql)
- [Evidence for the learning goals](docs/evidence.md)
