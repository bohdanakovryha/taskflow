package com.taskflow.core.command;

import com.taskflow.core.TestData;
import com.taskflow.core.board.KanbanBoard;
import com.taskflow.core.exception.InvalidTaskStateException;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Status;
import com.taskflow.core.service.TaskStatusService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandHistoryTest {

    private KanbanBoard board;
    private PracticeTask task;
    private CommandHistory history;

    @BeforeEach
    void setUp() {
        board = new KanbanBoard(new TaskStatusService());
        task = TestData.practiceTask(1L);
        board.add(task);
        history = new CommandHistory();
    }

    @Test
    void undo_restoresPreviousColumn() {
        history.execute(new MoveTaskCommand(board, task, Status.IN_PROGRESS));
        history.execute(new MoveTaskCommand(board, task, Status.IN_REVIEW));

        assertTrue(history.undo());

        assertEquals(Status.IN_PROGRESS, task.getStatus());
        assertEquals(List.of(task), board.column(Status.IN_PROGRESS));
    }

    @Test
    void redo_repeatsUndoneCommand() {
        history.execute(new MoveTaskCommand(board, task, Status.IN_PROGRESS));
        history.undo();

        assertTrue(history.redo());

        assertEquals(Status.IN_PROGRESS, task.getStatus());
        assertFalse(history.canRedo());
    }

    @Test
    void newCommand_clearsRedo() {
        history.execute(new MoveTaskCommand(board, task, Status.IN_PROGRESS));
        history.undo();
        history.execute(new MoveTaskCommand(board, task, Status.IN_PROGRESS));

        assertFalse(history.canRedo());
    }

    @Test
    void emptyHistory_undoAndRedoReturnFalse() {
        assertFalse(history.undo());
        assertFalse(history.redo());
    }

    @Test
    void failedCommand_isNotRemembered() {
        assertThrows(InvalidTaskStateException.class,
                () -> history.execute(new MoveTaskCommand(board, task, Status.DONE)));

        assertFalse(history.canUndo());
    }

    @Test
    void history_mostRecentFirst() {
        history.execute(new MoveTaskCommand(board, task, Status.IN_PROGRESS));
        history.execute(new MoveTaskCommand(board, task, Status.IN_REVIEW));

        assertEquals(List.of("Move task 1 to IN_REVIEW", "Move task 1 to IN_PROGRESS"), history.history());
    }

    @Test
    void undo_beforeExecute_throws() {
        MoveTaskCommand command = new MoveTaskCommand(board, task, Status.IN_PROGRESS);

        assertThrows(IllegalStateException.class, command::undo);
    }
}
