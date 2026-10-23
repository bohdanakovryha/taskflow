package com.taskflow.core.board;

import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Status;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * Answers the question "what should I work on next?".
 * Tasks are always returned with the most urgent one first.
 */
public class NextTaskPlanner {

    /**
     * Earliest deadline first (tasks without a deadline go last),
     * then higher priority, then lower id.
     */
    public static final Comparator<BaseTask> DEFAULT_ORDER = Comparator
            .comparing(BaseTask::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(task -> task.getPriority().getWeight(), Comparator.reverseOrder())
            .thenComparing(BaseTask::getId);

    private final PriorityQueue<BaseTask> queue;

    public NextTaskPlanner() {
        this(DEFAULT_ORDER);
    }

    public NextTaskPlanner(Comparator<BaseTask> order) {
        this.queue = new PriorityQueue<>(Objects.requireNonNull(order, "order must not be null"));
    }

    /**
     * Adds a task to the plan. Finished tasks are ignored.
     *
     * @return {@code true} if the task was added
     */
    public boolean add(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        if (task.getStatus() == Status.DONE) {
            return false;
        }
        return queue.add(task);
    }

    public void addAll(Collection<? extends BaseTask> tasks) {
        tasks.forEach(this::add);
    }

    /**
     * Returns the most urgent task without removing it.
     */
    public Optional<BaseTask> peekNext() {
        return Optional.ofNullable(queue.peek());
    }

    /**
     * Removes and returns the most urgent task.
     */
    public Optional<BaseTask> takeNext() {
        return Optional.ofNullable(queue.poll());
    }

    /**
     * Returns up to {@code limit} most urgent tasks in order, without removing them.
     * A copy of the queue is used because iterating a PriorityQueue directly
     * does not visit the tasks in order.
     */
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
