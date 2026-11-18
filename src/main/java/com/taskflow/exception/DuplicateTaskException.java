package com.taskflow.exception;

/**
 * Thrown when we try to create a task with an id that is already used by another task.
 */
public class DuplicateTaskException extends TaskFlowException {

    private static final long serialVersionUID = 1L;

    public DuplicateTaskException(long taskId) {
        super("Task with id " + taskId + " already exists");
    }
}
