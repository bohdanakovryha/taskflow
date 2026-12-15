# Data structures and algorithms in TaskFlow

Short list of the data structures used in the project and where to find them.

## Data structures

- `LinkedHashMap` in `InMemoryRepository` — stores tasks by id, keeps insertion order
- `EnumMap` in `KanbanBoard` — one column per status
- `ArrayList` in each `KanbanBoard` column — tasks in the order they were added
- `HashSet` for a task's tags — no duplicate tags
- `HashMap<Tag, Set<Long>>` in `TagIndex` — find tasks by tag fast, without checking every task
- `PriorityQueue` in `NextTaskPlanner` — the most urgent task is always on top
- `ArrayDeque` in `CommandHistory` — the undo and redo stacks

## Algorithms

- `TaskStatistics` — one loop over all tasks, builds counts/sums/averages with `Map`/`EnumMap`
  (e.g. tasks per status, average progress per skill)
- `TaskComparators` + `strategy` package — `Comparator`s combined with `thenComparing`;
  `NextTaskPlanner` picks one at runtime

Sorting, searching and topological sort (merge sort, binary search, Kahn's algorithm) used to live
here too, but nothing in the app actually called them. They were moved to a separate project,
[task-algorithms](../../task-algorithms) — see its own `README.md`.
