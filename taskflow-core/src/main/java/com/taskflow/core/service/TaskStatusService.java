package com.taskflow.core.service;

import com.taskflow.core.exception.InvalidTaskStateException;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.Status;

import java.util.Objects;

// Holds the task workflow: which status changes are allowed and how to apply them.
//
// TODO        -> IN_PROGRESS
// IN_PROGRESS -> IN_REVIEW | TODO
// IN_REVIEW   -> DONE | IN_PROGRESS
// DONE        -> (final, cannot move anywhere else)
public class TaskStatusService {

    public boolean canMove(Status from, Status to) {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        return switch (from) {
            case TODO -> to == Status.IN_PROGRESS;
            case IN_PROGRESS -> to == Status.IN_REVIEW || to == Status.TODO;
            case IN_REVIEW -> to == Status.DONE || to == Status.IN_PROGRESS;
            case DONE -> false;
        };
    }

    // Moves the task to the next status if that move is allowed.
    // Throws InvalidTaskStateException otherwise.
    public void changeStatus(BaseTask task, Status next) {
        Objects.requireNonNull(task, "task must not be null");
        if (!canMove(task.getStatus(), next)) {
            throw new InvalidTaskStateException(task.getStatus(), next);
        }
        task.setStatus(next);
    }

    // Sets a previous status directly, without checking the workflow rules.
    // Only meant to be used by undo - use changeStatus everywhere else.
    public void revertStatus(BaseTask task, Status previous) {
        Objects.requireNonNull(task, "task must not be null");
        task.setStatus(previous);
    }
}
