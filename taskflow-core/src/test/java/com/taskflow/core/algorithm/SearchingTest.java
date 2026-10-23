package com.taskflow.core.algorithm;

import com.taskflow.core.TestData;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Priority;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchingTest {

    private static final LocalDate DAY = LocalDate.of(2026, 10, 19);
    private static final List<Integer> SORTED = List.of(1, 3, 3, 3, 7, 9);

    @Test
    void linearSearch_findsFirstMatch() {
        assertEquals(7, Searching.linearSearch(List.of(5, 7, 8), n -> n > 6).orElseThrow());
        assertTrue(Searching.linearSearch(List.of(1, 2), n -> n > 6).isEmpty());
    }

    @Test
    void binarySearch_foundAndMissing() {
        assertEquals(4, Searching.binarySearch(SORTED, Function.identity(), 7));
        assertEquals(-1, Searching.binarySearch(SORTED, Function.identity(), 4));
        assertEquals(-1, Searching.binarySearch(List.<Integer>of(), Function.identity(), 4));
    }

    @Test
    void lowerAndUpperBound_handleDuplicates() {
        assertEquals(1, Searching.lowerBound(SORTED, Function.identity(), 3));
        assertEquals(4, Searching.upperBound(SORTED, Function.identity(), 3));
    }

    @Test
    void bounds_targetOutsideRange() {
        assertEquals(0, Searching.lowerBound(SORTED, Function.identity(), 0));
        assertEquals(SORTED.size(), Searching.lowerBound(SORTED, Function.identity(), 100));
    }

    @Test
    void findDueBetween_returnsTasksInInclusiveRange() {
        List<BaseTask> sorted = List.of(
                task(1L, DAY.minusDays(2)),
                task(2L, DAY),
                task(3L, DAY.plusDays(1)),
                task(4L, DAY.plusDays(1)),
                task(5L, DAY.plusDays(5)));

        List<BaseTask> found = Searching.findDueBetween(sorted, DAY, DAY.plusDays(1));

        assertEquals(List.of(2L, 3L, 4L), found.stream().map(BaseTask::getId).toList());
    }

    @Test
    void findDueBetween_invalidRange_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> Searching.findDueBetween(List.of(), DAY, DAY.minusDays(1)));
    }

    private static BaseTask task(long id, LocalDate dueDate) {
        BaseTask task = new PracticeTask(id, "Task " + id, TestData.JAVA, Priority.MEDIUM);
        task.setDueDate(dueDate);
        return task;
    }
}
