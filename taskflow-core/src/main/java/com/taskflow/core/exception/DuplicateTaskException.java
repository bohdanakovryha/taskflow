package com.taskflow.core.exception;

/**
 * Thrown when trying to create a task with an id that is already taken.
 */
public class DuplicateTaskException extends TaskFlowException {

    private static final long serialVersionUID = 1L;

    public DuplicateTaskException(long taskId) {
        super("Task with id " + taskId + " already exists");
    }
}
