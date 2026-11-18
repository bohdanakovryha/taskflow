package com.taskflow.exception;

/**
 * Thrown when a task, skill or tag breaks one of our validation rules.
 */
public class TaskValidationException extends TaskFlowException {

    private static final long serialVersionUID = 1L;

    public TaskValidationException(String message) {
        super(message);
    }
}
