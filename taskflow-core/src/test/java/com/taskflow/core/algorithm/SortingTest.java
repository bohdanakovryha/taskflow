package com.taskflow.core.algorithm;

import com.taskflow.core.TestData;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Priority;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortingTest {

    @Test
    void mergeSort_matchesListSort() {
        Random random = new Random(42);
        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            numbers.add(random.nextInt(500));
        }
        List<Integer> expected = new ArrayList<>(numbers);
        expected.sort(Comparator.naturalOrder());

        List<Integer> sorted = Sorting.mergeSort(numbers, Comparator.naturalOrder());

        assertEquals(expected, sorted);
    }

    @Test
    void mergeSort_doesNotChangeInput() {
        List<Integer> numbers = List.of(3, 1, 2);

        assertEquals(List.of(1, 2, 3), Sorting.mergeSort(numbers, Comparator.naturalOrder()));
        assertEquals(List.of(3, 1, 2), numbers);
    }

    @Test
    void mergeSort_emptyAndSingleElement() {
        assertTrue(Sorting.mergeSort(List.<Integer>of(), Comparator.naturalOrder()).isEmpty());
        assertEquals(List.of(7), Sorting.mergeSort(List.of(7), Comparator.naturalOrder()));
    }

    @Test
    void mergeSort_isStable() {
        BaseTask a = new PracticeTask(1L, "A", TestData.JAVA, Priority.HIGH);
        BaseTask b = new PracticeTask(2L, "B", TestData.JAVA, Priority.LOW);
        BaseTask c = new PracticeTask(3L, "C", TestData.JAVA, Priority.HIGH);

        List<BaseTask> sorted = Sorting.mergeSort(List.of(a, b, c), TaskComparators.BY_PRIORITY_DESC);

        assertEquals(List.of(a, c, b), sorted);
    }

    @Test
    void comparators_combineWithThenComparing() {
        BaseTask noDeadline = new PracticeTask(1L, "beta", TestData.JAVA, Priority.HIGH);
        BaseTask today = new PracticeTask(2L, "Alpha", TestData.JAVA, Priority.LOW);
        today.setDueDate(LocalDate.of(2026, 10, 19));
        BaseTask todayToo = new PracticeTask(3L, "alpha 2", TestData.JAVA, Priority.LOW);
        todayToo.setDueDate(LocalDate.of(2026, 10, 19));

        List<BaseTask> sorted = Sorting.mergeSort(List.of(noDeadline, todayToo, today),
                TaskComparators.BY_DUE_DATE.thenComparing(TaskComparators.BY_TITLE));

        assertEquals(List.of(today, todayToo, noDeadline), sorted);
    }
}
