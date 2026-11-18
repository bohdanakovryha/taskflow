package com.taskflow.exception;

/**
 * Thrown when we look up a task by id and there is no such task.
 */
public class TaskNotFoundException extends TaskFlowException {

    private static final long serialVersionUID = 1L;

    private final long taskId;

    public TaskNotFoundException(long taskId) {
        super("Task with id " + taskId + " not found");
        this.taskId = taskId;
    }

    public long getTaskId() {
        return taskId;
    }
}
