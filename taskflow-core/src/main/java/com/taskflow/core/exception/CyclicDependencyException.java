package com.taskflow.core.exception;

// Thrown when tasks depend on each other in a cycle, so no valid order exists.
public class CyclicDependencyException extends TaskFlowException {

    private static final long serialVersionUID = 1L;

    public CyclicDependencyException() {
        super("Tasks have a cyclic dependency");
    }
}
