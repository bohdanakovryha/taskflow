package com.taskflow.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Runs commands and keeps track of them so we can undo / redo later.
 */
public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    // Runs the command and remembers it for undo.
    // Running a new command clears whatever was in the redo history.
    public void execute(Command command) {
        Objects.requireNonNull(command, "command must not be null");
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    // Returns false if there was nothing to undo.
    public boolean undo() {
        Command command = undoStack.poll();
        if (command == null) {
            return false;
        }
        command.undo();
        redoStack.push(command);
        return true;
    }

    // Returns false if there was nothing to redo.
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

    // Descriptions of the commands we ran, newest first.
    public List<String> history() {
        List<String> descriptions = new ArrayList<>();
        for (Command command : undoStack) {
            descriptions.add(command.description());
        }
        return descriptions;
    }
}
