package com.taskflow.core.board;

import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Status;
import com.taskflow.core.strategy.PrioritizationStrategy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;

// Answers "what should I work on next?".
// What counts as "most urgent" is decided by a PrioritizationStrategy, which can be swapped at runtime.
public class NextTaskPlanner {

    private PrioritizationStrategy strategy;
    private PriorityQueue<BaseTask> queue;

    public NextTaskPlanner(PrioritizationStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy must not be null");
        this.queue = new PriorityQueue<>(strategy.comparator());
    }

    // Switches to another strategy and re-sorts the tasks we already have.
    public void changeStrategy(PrioritizationStrategy newStrategy) {
        Objects.requireNonNull(newStrategy, "strategy must not be null");
        PriorityQueue<BaseTask> reordered = new PriorityQueue<>(newStrategy.comparator());
        reordered.addAll(queue);
        this.strategy = newStrategy;
        this.queue = reordered;
    }

    public PrioritizationStrategy getStrategy() {
        return strategy;
    }

    // Adds a task to the plan. Finished tasks are skipped. Returns true if it was added.
    public boolean add(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        if (task.getStatus() == Status.DONE) {
            return false;
        }
        return queue.add(task);
    }

    public void addAll(Collection<? extends BaseTask> tasks) {
        for (BaseTask task : tasks) {
            add(task);
        }
    }

    // Looks at the most urgent task without removing it.
    public Optional<BaseTask> peekNext() {
        return Optional.ofNullable(queue.peek());
    }

    // Removes and returns the most urgent task.
    public Optional<BaseTask> takeNext() {
        return Optional.ofNullable(queue.poll());
    }

    // Returns up to limit most urgent tasks in order, without removing them.
    // We copy the queue first because looping over a PriorityQueue directly does not give sorted order.
    public List<BaseTask> peekTop(int limit) {
        PriorityQueue<BaseTask> copy = new PriorityQueue<>(queue);
        List<BaseTask> result = new ArrayList<>();
        while (result.size() < limit && !copy.isEmpty()) {
            result.add(copy.poll());
        }
        return result;
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
