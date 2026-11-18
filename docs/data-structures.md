# Data structures and algorithms in TaskFlow

Short overview of the data structures and algorithms used in the project, and where to find them.

## Data structures

- `LinkedHashMap` in `InMemoryRepository` — stores tasks by id and keeps the order they were added in.
- `EnumMap` in `KanbanBoard` — one column per status.
- `ArrayList` for each column in `KanbanBoard` — holds tasks in the order they were added.
- `HashSet` for a task's tags — keeps the tags unique.
- `HashMap<Tag, Set<Long>>` in `TagIndex` — looks up task ids by tag without scanning every task.
- `PriorityQueue` in `NextTaskPlanner` — always keeps the most urgent task on top.
- `ArrayDeque` in `CommandHistory` — the undo and redo stacks.

## Algorithms

- **Task reports** (`TaskStatistics`) — loops over the tasks once and builds up counts, sums and averages with plain `Map`/`EnumMap` lookups (e.g. task counts per status or average progress per skill).
- **Task ordering** (`TaskComparators` + `strategy` package) — ready-made `Comparator`s combined with `thenComparing` into full ordering rules, picked at runtime by `NextTaskPlanner` (Strategy pattern, see [design.md](design.md)).

Hand-written sorting, searching and topological-sort algorithms (merge sort, binary search with
lower/upper bound range search, Kahn's algorithm on a task dependency graph) used to live here too,
but were never actually called by this application — only exercised by their own tests. They were
moved to a separate, dependency-free practice project: [task-algorithms](../../task-algorithms),
which has its own `README.md` explaining each one and why it was chosen.
