package com.taskflow.core.board;

import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Status;
import com.taskflow.core.service.TaskStatusService;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// Kanban board with one column per status.
// Each column is just a list, and tasks stay in the order they were added.
public class KanbanBoard {

    private final Map<Status, List<BaseTask>> columns = new EnumMap<>(Status.class);
    private final TaskStatusService statusService;

    public KanbanBoard(TaskStatusService statusService) {
        this.statusService = Objects.requireNonNull(statusService, "statusService must not be null");
        for (Status status : Status.values()) {
            columns.put(status, new ArrayList<>());
        }
    }

    // Adds the task to the column that matches its current status.
    // Throws IllegalArgumentException if the task is already on the board.
    public void add(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        if (contains(task)) {
            throw new IllegalArgumentException("Task " + task.getId() + " is already on the board");
        }
        columns.get(task.getStatus()).add(task);
    }

    // Returns true if the task was found on the board and got removed.
    public boolean remove(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        return columns.get(task.getStatus()).remove(task);
    }

    public boolean contains(BaseTask task) {
        Objects.requireNonNull(task, "task must not be null");
        return columns.get(task.getStatus()).contains(task);
    }

    // Moves the task to another column, checking the workflow rules first.
    // Throws InvalidTaskStateException if that move is not allowed.
    public void move(BaseTask task, Status target) {
        requireOnBoard(task);
        Status current = task.getStatus();
        statusService.changeStatus(task, target);
        relocate(task, current, target);
    }

    // Puts the task back into a previous column, skipping the workflow checks.
    // This is only used by undo.
    public void restore(BaseTask task, Status previous) {
        requireOnBoard(task);
        Status current = task.getStatus();
        statusService.revertStatus(task, previous);
        relocate(task, current, previous);
    }

    // Returns a copy of one column so callers cannot change the board by accident.
    public List<BaseTask> column(Status status) {
        return List.copyOf(columns.get(status));
    }

    // How many tasks are in each column.
    public Map<Status, Integer> sizes() {
        Map<Status, Integer> sizes = new EnumMap<>(Status.class);
        for (Map.Entry<Status, List<BaseTask>> entry : columns.entrySet()) {
            sizes.put(entry.getKey(), entry.getValue().size());
        }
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
