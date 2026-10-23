package com.taskflow.core.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Executes commands and supports undo / redo.
 */
public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    /**
     * Executes the command and remembers it. A new command clears the redo history.
     * If the command fails, nothing is remembered.
     */
    public void execute(Command command) {
        Objects.requireNonNull(command, "command must not be null");
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    /**
     * @return {@code false} if there is nothing to undo
     */
    public boolean undo() {
        Command command = undoStack.poll();
        if (command == null) {
            return false;
        }
        command.undo();
        redoStack.push(command);
        return true;
    }

    /**
     * @return {@code false} if there is nothing to redo
     */
    public boolean redo() {
        Command command = redoStack.poll();
        if (command == null) {
            return false;
        }
        command.execute();
        undoStack.push(command);
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Descriptions of executed commands, most recent first.
     */
    public List<String> history() {
        return undoStack.stream().map(Command::description).toList();
    }
}
