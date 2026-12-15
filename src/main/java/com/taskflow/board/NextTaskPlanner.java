package com.taskflow.board;

import com.taskflow.model.BaseTask;
import com.taskflow.model.Status;
import com.taskflow.strategy.PrioritizationStrategy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * Answers "what should I work on next?". What counts as "most urgent" is decided by a PrioritizationStrategy, which can be swapped at runtime.
 */
public class NextTaskPlanner {

    private PrioritizationStrategy strategy;
    private PriorityQueue<BaseTask> queue;

    public NextTaskPlanner(PrioritizationStrategy strategy) {
        this.strategy = strategy;
        this.queue = new PriorityQueue<>(strategy.comparator());
    }

    public void changeStrategy(PrioritizationStrategy newStrategy) {
        PriorityQueue<BaseTask> reordered = new PriorityQueue<>(newStrategy.comparator());
        reordered.addAll(queue);
        this.strategy = newStrategy;
        this.queue = reordered;
    }

    public PrioritizationStrategy getStrategy() {
        return strategy;
    }

    public boolean add(BaseTask task) {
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

    public Optional<BaseTask> peekNext() {
        return Optional.ofNullable(queue.peek());
    }

    public Optional<BaseTask> takeNext() {
        return Optional.ofNullable(queue.poll());
    }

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
