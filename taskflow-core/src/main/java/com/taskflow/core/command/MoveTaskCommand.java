package com.taskflow.core.command;

import com.taskflow.core.board.KanbanBoard;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Status;

import java.util.Objects;

/**
 * Moves a task on the Kanban board and remembers its previous status, so the move can be undone.
 */
public class MoveTaskCommand implements Command {

    private final KanbanBoard board;
    private final BaseTask task;
    private final Status target;
    private Status previous;

    public MoveTaskCommand(KanbanBoard board, BaseTask task, Status target) {
        this.board = Objects.requireNonNull(board, "board must not be null");
        this.task = Objects.requireNonNull(task, "task must not be null");
        this.target = Objects.requireNonNull(target, "target must not be null");
    }

    @Override
    public void execute() {
        Status current = task.getStatus();
        board.move(task, target);
        previous = current;
    }

    @Override
    public void undo() {
        if (previous == null) {
            throw new IllegalStateException("Command has not been executed yet");
        }
        board.restore(task, previous);
    }

    @Override
    public String description() {
        return "Move task " + task.getId() + " to " + target;
    }
}
