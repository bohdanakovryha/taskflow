# Design: SOLID principles and design patterns in TaskFlow

## SOLID

| Principle | Where in the code | What it gives |
|---|---|---|
| **S** — Single Responsibility | The model only holds data. Each service has one job: `TaskStatusService` (workflow), `TaskTagService` (tags), `DeadlineService` (deadlines), `TaskProgressService` (progress), `TaskValidator` (business rules), `TaskStatistics` (reports) | A change in one rule touches one class; classes are small and easy to test |
| **O** — Open/Closed | `PrioritizationStrategy`: a new ordering rule is a new class; `NextTaskPlanner` does not change. `ProgressCalculator<T>`: a calculator per task type | New behaviour is added without editing tested code |
| **L** — Liskov Substitution | `StudyTask`, `PracticeTask`, `ProjectTask` can be used wherever `BaseTask` is expected. `ProgressContractTest` checks that every subclass keeps the same contract (progress in [0, 1], hours ≥ 0) | Code that works with `BaseTask` never needs `instanceof` checks to behave correctly |
| **I** — Interface Segregation | `ReadOnlyRepository` (find, count) is separate from `Repository` (save, delete) | Readers depend only on what they use and cannot change data by mistake |
| **D** — Dependency Inversion | `InMemoryTaskService` depends on the `Repository` interface, not on `InMemoryRepository` directly. `TaskFactory` receives ids through a `LongSupplier`. `NextTaskPlanner` receives a `PrioritizationStrategy` | Implementations can be replaced (in-memory → database, real → mock in tests) without changing the classes that use them |

## Design patterns

| Pattern | Class | Problem it solves |
|---|---|---|
| **Builder** | `TaskSpecification.Builder` | A task has a few required and many optional fields; building it step by step, by name, is easier to read than one long constructor |
| **Factory** | `TaskFactory` | Callers should not know which `BaseTask` subclass to create or how to fill it |
| **Strategy** | `PrioritizationStrategy` + 3 implementations | Different ways to choose the next task, switchable at runtime |
| **Singleton** | `IdGenerator` (enum) | One shared id sequence for the whole application |
| **Command** | `Command`, `MoveTaskCommand`, `CommandHistory` | Undo / redo of board moves |

## Ideas taken from the books

**Clean Code (R. Martin), chapters 1–3 and 10**

- Names reveal intent: `canMove`, `takeNext`, `isOverdue` instead of `get2`, `proc`, `check`.
- Functions are small and do one thing: `TaskFactory.create` delegates to `createStudyTask` and `createPracticeTask`.
- One level of abstraction per function: services call well-named helpers instead of mixing details.
- Classes are small and have one reason to change (see SRP above).
- Errors are reported with exceptions that carry a clear message, not with return codes.

**Head First Design Patterns, chapters 1, 4, 5**

- Encapsulate what varies: the ordering rule varies, so it lives in a strategy.
- Program to an interface, not an implementation: `Repository`, `PrioritizationStrategy`, `ProgressCalculator`.
- Favor composition over inheritance: the planner has a strategy instead of having a subclass per rule.
- Depend upon abstractions: the factory depends on `LongSupplier`, not on `IdGenerator`.
