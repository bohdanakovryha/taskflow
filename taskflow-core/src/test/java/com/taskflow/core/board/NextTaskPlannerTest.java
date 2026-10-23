package com.taskflow.core.board;

import com.taskflow.core.TestData;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Status;
import com.taskflow.core.strategy.DeadlineFirstStrategy;
import com.taskflow.core.strategy.PriorityFirstStrategy;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NextTaskPlannerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 10, 19);

    private static PracticeTask task(long id, LocalDate dueDate, Priority priority) {
        PracticeTask task = new PracticeTask(id, "Task " + id, TestData.JAVA, priority);
        task.setDueDate(dueDate);
        return task;
    }

    @Test
    void takeNext_deadlineStrategy_returnsEarliestDeadlineFirst() {
        NextTaskPlanner planner = new NextTaskPlanner(new DeadlineFirstStrategy());
        BaseTask later = task(1L, TODAY.plusDays(5), Priority.CRITICAL);
        BaseTask sooner = task(2L, TODAY.plusDays(1), Priority.LOW);
        BaseTask noDeadline = task(3L, null, Priority.CRITICAL);
        planner.addAll(List.of(later, noDeadline, sooner));

        assertEquals(sooner, planner.takeNext().orElseThrow());
        assertEquals(later, planner.takeNext().orElseThrow());
        assertEquals(noDeadline, planner.takeNext().orElseThrow());
        assertTrue(planner.takeNext().isEmpty());
    }

    @Test
    void changeStrategy_reordersPlannedTasks() {
        NextTaskPlanner planner = new NextTaskPlanner(new DeadlineFirstStrategy());
        BaseTask soonLow = task(1L, TODAY, Priority.LOW);
        BaseTask laterCritical = task(2L, TODAY.plusDays(3), Priority.CRITICAL);
        planner.addAll(List.of(soonLow, laterCritical));
        assertEquals(soonLow, planner.peekNext().orElseThrow());

        planner.changeStrategy(new PriorityFirstStrategy());

        assertEquals(laterCritical, planner.peekNext().orElseThrow());
        assertEquals("priority", planner.getStrategy().name());
        assertEquals(2, planner.size());
    }

    @Test
    void add_doneTask_isIgnored() {
        NextTaskPlanner planner = new NextTaskPlanner(new DeadlineFirstStrategy());
        BaseTask done = task(1L, TODAY, Priority.HIGH);
        done.setStatus(Status.DONE);

        assertFalse(planner.add(done));
        assertTrue(planner.isEmpty());
    }

    @Test
    void peekTop_returnsSortedPrefixWithoutRemoving() {
        NextTaskPlanner planner = new NextTaskPlanner(new DeadlineFirstStrategy());
        BaseTask first = task(1L, TODAY.plusDays(1), Priority.MEDIUM);
        BaseTask second = task(2L, TODAY.plusDays(2), Priority.MEDIUM);
        BaseTask third = task(3L, TODAY.plusDays(3), Priority.MEDIUM);
        planner.addAll(List.of(third, first, second));

        assertEquals(List.of(first, second), planner.peekTop(2));
        assertEquals(3, planner.size());
    }
}
