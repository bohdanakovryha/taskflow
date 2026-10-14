package com.taskflow.core.exception;

import com.taskflow.core.model.Status;

// Thrown when someone tries to move a task to a status that is not allowed
// from where the task currently is, e.g. jumping straight from TODO to DONE.
public class InvalidTaskStateException extends TaskFlowException {

    private static final long serialVersionUID = 1L;

    private final Status from;
    private final Status to;

    public InvalidTaskStateException(Status from, Status to) {
        super("Cannot move task from " + from + " to " + to);
        this.from = from;
        this.to = to;
    }

    public Status getFrom() {
        return from;
    }

    public Status getTo() {
        return to;
    }
}
