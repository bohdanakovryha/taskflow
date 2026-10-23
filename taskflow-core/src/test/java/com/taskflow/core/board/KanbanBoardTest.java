package com.taskflow.core.board;

import com.taskflow.core.TestData;
import com.taskflow.core.exception.InvalidTaskStateException;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Status;
import com.taskflow.core.service.TaskStatusService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KanbanBoardTest {

    private KanbanBoard board;
    private PracticeTask task;

    @BeforeEach
    void setUp() {
        board = new KanbanBoard(new TaskStatusService());
        task = TestData.practiceTask(1L);
        board.add(task);
    }

    @Test
    void add_putsTaskIntoColumnOfItsStatus() {
        assertEquals(List.of(task), board.column(Status.TODO));
        assertTrue(board.contains(task));
    }

    @Test
    void add_sameTaskTwice_throws() {
        assertThrows(IllegalArgumentException.class, () -> board.add(task));
    }

    @Test
    void move_allowedTransition_movesBetweenColumns() {
        board.move(task, Status.IN_PROGRESS);

        assertTrue(board.column(Status.TODO).isEmpty());
        assertEquals(List.of(task), board.column(Status.IN_PROGRESS));
        assertEquals(Status.IN_PROGRESS, task.getStatus());
    }

    @Test
    void move_forbiddenTransition_throwsAndKeepsColumn() {
        assertThrows(InvalidTaskStateException.class, () -> board.move(task, Status.DONE));

        assertEquals(List.of(task), board.column(Status.TODO));
    }

    @Test
    void move_taskNotOnBoard_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> board.move(TestData.practiceTask(2L), Status.IN_PROGRESS));
    }

    @Test
    void restore_ignoresWorkflowRules() {
        board.move(task, Status.IN_PROGRESS);
        board.move(task, Status.IN_REVIEW);
        board.move(task, Status.DONE);

        board.restore(task, Status.IN_REVIEW);

        assertEquals(List.of(task), board.column(Status.IN_REVIEW));
    }

    @Test
    void sizes_listsAllColumnsInWorkflowOrder() {
        board.add(TestData.studyTask(2L, 3));
        board.move(task, Status.IN_PROGRESS);

        Map<Status, Integer> sizes = board.sizes();

        assertEquals(List.of(Status.TODO, Status.IN_PROGRESS, Status.IN_REVIEW, Status.DONE),
                List.copyOf(sizes.keySet()));
        assertEquals(1, sizes.get(Status.TODO));
        assertEquals(1, sizes.get(Status.IN_PROGRESS));
        assertEquals(0, sizes.get(Status.DONE));
    }

    @Test
    void remove_deletesTask() {
        assertTrue(board.remove(task));
        assertFalse(board.contains(task));
    }
}
