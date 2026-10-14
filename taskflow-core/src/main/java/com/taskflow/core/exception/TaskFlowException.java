package com.taskflow.core.exception;

// Base class for all our own exceptions, so we can catch "any TaskFlow error" in one place.
public class TaskFlowException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TaskFlowException(String message) {
        super(message);
    }

    public TaskFlowException(String message, Throwable cause) {
        super(message, cause);
    }
}
