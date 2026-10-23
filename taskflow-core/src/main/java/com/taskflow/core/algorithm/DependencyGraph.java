package com.taskflow.core.algorithm;

import com.taskflow.core.exception.CyclicDependencyException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Directed graph of task dependencies: "task B can start only after task A is done".
public class DependencyGraph {

    private final Map<Long, Set<Long>> dependents = new LinkedHashMap<>();

    public void addTask(long taskId) {
        dependents.putIfAbsent(taskId, new LinkedHashSet<>());
    }

    // Declares that taskId can start only after dependsOnId is done.
    public void addDependency(long taskId, long dependsOnId) {
        if (taskId == dependsOnId) {
            throw new IllegalArgumentException("A task cannot depend on itself");
        }
        addTask(taskId);
        addTask(dependsOnId);
        dependents.get(dependsOnId).add(taskId);
    }

    // Ids of tasks that must be done before taskId can start.
    public Set<Long> prerequisitesOf(long taskId) {
        Set<Long> result = new LinkedHashSet<>();
        for (Map.Entry<Long, Set<Long>> entry : dependents.entrySet()) {
            if (entry.getValue().contains(taskId)) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    // A task can start when all of its prerequisites are done.
    public boolean canStart(long taskId, Set<Long> doneTaskIds) {
        return doneTaskIds.containsAll(prerequisitesOf(taskId));
    }

    // Returns an order in which all tasks can be done, so that every task comes after the tasks it depends on (Kahn's algorithm).
    // Throws CyclicDependencyException if tasks depend on each other in a cycle.
    public List<Long> topologicalOrder() {
        Map<Long, Integer> inDegree = new HashMap<>();
        for (Long id : dependents.keySet()) {
            inDegree.put(id, 0);
        }
        for (Set<Long> targets : dependents.values()) {
            for (Long id : targets) {
                inDegree.merge(id, 1, Integer::sum);
            }
        }

        Deque<Long> ready = new ArrayDeque<>();
        for (Long id : dependents.keySet()) {
            if (inDegree.get(id) == 0) {
                ready.add(id);
            }
        }

        List<Long> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            Long id = ready.poll();
            order.add(id);
            for (Long next : dependents.get(id)) {
                if (inDegree.merge(next, -1, Integer::sum) == 0) {
                    ready.add(next);
                }
            }
        }

        if (order.size() < dependents.size()) {
            throw new CyclicDependencyException();
        }
        return order;
    }
}
