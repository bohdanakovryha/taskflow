package com.taskflow.command;

import com.taskflow.board.KanbanBoard;
import com.taskflow.model.BaseTask;
import com.taskflow.model.Status;

/**
 * Moves a task on the board and remembers where it came from, so the move can be undone later.
 */
public class MoveTaskCommand implements Command {

    private final KanbanBoard board;
    private final BaseTask task;
    private final Status target;
    private Status previous;

    public MoveTaskCommand(KanbanBoard board, BaseTask task, Status target) {
        this.board = board;
        this.task = task;
        this.target = target;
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
