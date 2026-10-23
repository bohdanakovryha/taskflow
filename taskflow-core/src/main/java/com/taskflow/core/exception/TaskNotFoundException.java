package com.taskflow.core.exception;

/**
 * Thrown when a task with the requested id does not exist.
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
