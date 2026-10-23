# Evidence for the learning goals

| Learning goal | What was done | Evidence |
|---|---|---|
| Inheritance, encapsulation and polymorphism | Sealed `BaseTask` with 3 subclasses; private fields and read-only collection copies; `ProgressCalculator<T>` with 3 implementations | [PR TF-2](https://github.com/bohdanakovryha/taskflow/pull/2) |
| OOP and Java core features (collections, exceptions, generics, streams) | Generic `Repository<T, ID>`, custom exception hierarchy, `TaskStatistics` on the Stream API, records, sealed classes, pattern matching | [PR TF-3](https://github.com/bohdanakovryha/taskflow/pull/3), [PR TF-4](https://github.com/bohdanakovryha/taskflow/pull/4) |
| Data structures (List, Set, Map, Queue) and algorithms | `EnumMap`, `PriorityQueue`, `ArrayDeque`, inverted index on `HashMap` + `HashSet`; merge sort, binary search, topological sort | [PR TF-5](https://github.com/bohdanakovryha/taskflow/pull/5), [PR TF-6](https://github.com/bohdanakovryha/taskflow/pull/6) |
| Document the chosen data structures and algorithms | `docs/data-structures.md` | [docs/data-structures.md](data-structures.md) |
| SOLID | Services with one responsibility, strategies (OCP), `ProgressContractTest` (LSP), `ReadOnlyRepository` (ISP), constructor injection (DIP) | [docs/design.md](design.md), [PR TF-8](https://github.com/bohdanakovryha/taskflow/pull/8) |
| At least three design patterns | Builder, Factory, Strategy, Singleton, Command | [PR TF-5](https://github.com/bohdanakovryha/taskflow/pull/5), [PR TF-7](https://github.com/bohdanakovryha/taskflow/pull/7), [PR TF-8](https://github.com/bohdanakovryha/taskflow/pull/8) |
| Data persistence and entity relationships in a relational database | Flyway schema with FKs and indexes; JPA `@ManyToOne`, `@ManyToMany`, `@OneToMany` | [PR TF-9](https://github.com/bohdanakovryha/taskflow/pull/9), [PR TF-10](https://github.com/bohdanakovryha/taskflow/pull/10), [PR TF-11](https://github.com/bohdanakovryha/taskflow/pull/11) |
| At least 3 tasks with database changes | TF-9, TF-10, TF-11, TF-14 | [Jira board](https://bohdanakovryhawork.atlassian.net/jira/software/projects/TF/boards/34/backlog) |
| Spring Boot project: REST, CRUD, database, validation, exception handling, unit tests | `taskflow-api` | [PR TF-12](https://github.com/bohdanakovryha/taskflow/pull/12), [PR TF-13](https://github.com/bohdanakovryha/taskflow/pull/13), [PR TF-14](https://github.com/bohdanakovryha/taskflow/pull/14), [PR TF-15](https://github.com/bohdanakovryha/taskflow/pull/15) |
| Unit tests with JUnit and test coverage | JUnit 5 + Mockito; JaCoCo check ≥ 70% | Screenshot of the JaCoCo report: [docs/img/jacoco-core.png](img/jacoco-core.png), [docs/img/jacoco-api.png](img/jacoco-api.png) |
| At least 10 tasks in IntelliJ IDEA | TF-1 … TF-16 | [GitHub pull requests list](https://github.com/bohdanakovryha/taskflow/pulls?q=is%3Apr) |
| At least 10 Git tasks incl. merge conflict | 16 pull requests; conflict between TF-7 and TF-8 resolved | [PR TF-8](https://github.com/bohdanakovryha/taskflow/pull/8), screenshot [docs/img/merge-conflict.jpg](img/merge-conflict.jpg) |
| At least 5 Jira tickets through the full lifecycle | TF-9 … TF-13: description, story points, In Progress → In Review → Done, comment, logged time | [Jira board](https://bohdanakovryhawork.atlassian.net/jira/software/projects/TF/boards/34/backlog), sprint report screenshot [docs/img/sprint-report.png](img/sprint-report.png) |
| Relational database documentation (indexes, foreign keys, transactions) | Practice queries with EXPLAIN, FK errors, transactions and isolation | [docs/sql/queries.sql](sql/queries.sql), [docs/sql/queries-tags-checklist.sql](sql/queries-tags-checklist.sql) |
| NoSQL storage types | Comparison and fit for TaskFlow | [docs/nosql.md](nosql.md) |
