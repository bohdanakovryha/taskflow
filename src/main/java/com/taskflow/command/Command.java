package com.taskflow.command;

/**
 * Something that can be done and then undone, like moving a task on the board.
 */
public interface Command {

    void execute();

    void undo();

    // Short text for logs/history, e.g. "Move task 3 to IN_REVIEW".
    String description();
}
