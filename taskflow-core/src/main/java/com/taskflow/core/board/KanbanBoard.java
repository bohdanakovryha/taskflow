package com.taskflow.core.board;

import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Status;
import com.taskflow.core.service.TaskStatusService;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Kanban board with one column per status.
 * Each column keeps its tasks in the order they were added.
 */
public class KanbanBoard {

    private final Map<Status, List<BaseTask>> columns = new EnumMap<>(Status.class);
    private final TaskStatusService statusService;

    public KanbanBoard(TaskStatusService statusService) {
        this.statusService = Objects.requireNonNull(statusService, "statusService must not be null");
        for (Status status : Status.values()) {
            columns.put(status, new ArrayList<>());
        }
    }

    /**
     * Adds the task to the column that matches its current status.
     *
     * @throws IllegalArgumentException if the task is already on the board
     */
    public void add(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        if (contains(task)) {
            throw new IllegalArgumentException("Task " + task.getId() + " is already on the board");
        }
        columns.get(task.getStatus()).add(task);
    }

    /**
     * @return {@code true} if the task was on the board and has been removed
     */
    public boolean remove(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        return columns.get(task.getStatus()).remove(task);
    }

    public boolean contains(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        return columns.get(task.getStatus()).contains(task);
    }

    /**
     * Moves the task to another column, following the workflow rules.
     *
     * @throws com.taskflow.core.exception.InvalidTaskStateException if the transition is not allowed
     */
    public void move(BaseTask task, Status target) {
        requireOnBoard(task);
        Status current = task.getStatus();
        statusService.changeStatus(task, target);
        relocate(task, current, target);
    }

    /**
     * Puts the task back into a previous column, without workflow checks. Used by undo.
     */
    public void restore(BaseTask task, Status previous) {
        requireOnBoard(task);
        Status current = task.getStatus();
        statusService.revertStatus(task, previous);
        relocate(task, current, previous);
    }

    /**
     * Returns a read-only copy of one column.
     */
    public List<BaseTask> column(Status status) {
        return List.copyOf(columns.get(status));
    }

    /**
     * Number of tasks in every column, in workflow order.
     */
    public Map<Status, Integer> sizes() {
        Map<Status, Integer> sizes = new EnumMap<>(Status.class);
        columns.forEach((status, tasks) -> sizes.put(status, tasks.size()));
        return sizes;
    }

    private void relocate(BaseTask task, Status from, Status to) {
        columns.get(from).remove(task);
        columns.get(to).add(task);
    }

    private void requireOnBoard(BaseTask task) {
        if (!contains(task)) {
            throw new IllegalArgumentException("Task " + task.getId() + " is not on the board");
        }
    }
}
