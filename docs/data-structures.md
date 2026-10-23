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
- `ArrayDeque` in `DependencyGraph` — the queue of tasks that are ready to start, used by `topologicalOrder()`.
- `LinkedHashMap<Long, Set<Long>>` in `DependencyGraph` — adjacency list of task dependencies.

## Algorithms

- **Merge sort** (`Sorting.mergeSort`) — splits the list in half, sorts each half, then merges them back together in order. Keeps the original order of equal elements (a stable sort), which matters once a comparator combines several fields with `thenComparing`.
- **Linear search** (`Searching.linearSearch`) — checks items one by one until the given condition matches.
- **Binary search / lower bound / upper bound** (`Searching`) — work on a list that is already sorted by some key. `binarySearch` finds one matching element, `lowerBound`/`upperBound` find the first and last position where a key could sit, which is what's needed to find a range of matches instead of a single one.
- **Range search** (`Searching.findDueBetween`) — uses `lowerBound` and `upperBound` to grab all tasks due between two dates from a list sorted by due date.
- **Topological sort / Kahn's algorithm** (`DependencyGraph.topologicalOrder`) — orders tasks so that every task comes after all the tasks it depends on. Throws `CyclicDependencyException` if the dependencies form a cycle (no valid order exists).
- **Task reports** (`TaskStatistics`) — loops over the tasks once and builds up counts, sums and averages with plain `Map`/`EnumMap` lookups (e.g. task counts per status or average progress per skill).
