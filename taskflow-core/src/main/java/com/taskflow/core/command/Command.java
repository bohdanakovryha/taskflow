package com.taskflow.core.command;

/**
 * An action that can be executed and undone.
 */
public interface Command {

    void execute();

    void undo();

    /**
     * Short human-readable description, e.g. "Move task 3 to IN_REVIEW".
     */
    String description();
}
