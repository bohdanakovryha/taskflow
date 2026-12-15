package com.taskflow.board;

import com.taskflow.model.BaseTask;
import com.taskflow.model.Status;
import com.taskflow.service.TaskStatusService;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Kanban board with one column per status. Each column is just a list, and tasks stay in the order they were added.
 */
public class KanbanBoard {

    private final Map<Status, List<BaseTask>> columns = new EnumMap<>(Status.class);
    private final TaskStatusService statusService;

    public KanbanBoard(TaskStatusService statusService) {
        this.statusService = statusService;
        for (Status status : Status.values()) {
            columns.put(status, new ArrayList<>());
        }
    }

    public void add(BaseTask task) {
        if (contains(task)) {
            throw new IllegalArgumentException("Task " + task.getId() + " is already on the board");
        }
        columns.get(task.getStatus()).add(task);
    }

    public boolean remove(BaseTask task) {
        return columns.get(task.getStatus()).remove(task);
    }

    public boolean contains(BaseTask task) {
        return columns.get(task.getStatus()).contains(task);
    }

    public void move(BaseTask task, Status target) {
        requireOnBoard(task);
        Status current = task.getStatus();
        statusService.changeStatus(task, target);
        relocate(task, current, target);
    }

    public void restore(BaseTask task, Status previous) {
        requireOnBoard(task);
        Status current = task.getStatus();
        statusService.revertStatus(task, previous);
        relocate(task, current, previous);
    }

    public List<BaseTask> column(Status status) {
        return List.copyOf(columns.get(status));
    }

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
