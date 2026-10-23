package com.taskflow.core.algorithm;

import com.taskflow.core.model.BaseTask;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

// Search algorithms used across TaskFlow.
public final class Searching {

    private Searching() {
    }

    // Returns the first element that matches the condition, checking items one by one.
    public static <T> Optional<T> linearSearch(List<? extends T> items, Predicate<? super T> condition) {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(condition, "condition must not be null");
        for (T item : items) {
            if (condition.test(item)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    // Binary search by key. The list must already be sorted by the same key.
    // Returns the index of an element with this key, or -1 if there is none.
    public static <T, K extends Comparable<? super K>> int binarySearch(
            List<? extends T> sorted, Function<? super T, ? extends K> keyExtractor, K target) {
        int index = lowerBound(sorted, keyExtractor, target);
        if (index < sorted.size() && keyExtractor.apply(sorted.get(index)).compareTo(target) == 0) {
            return index;
        }
        return -1;
    }

    // Index of the first element whose key is greater than or equal to target.
    // Returns sorted.size() if all keys are smaller.
    public static <T, K extends Comparable<? super K>> int lowerBound(
            List<? extends T> sorted, Function<? super T, ? extends K> keyExtractor, K target) {
        int low = 0;
        int high = sorted.size();
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (keyExtractor.apply(sorted.get(middle)).compareTo(target) < 0) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }

    // Index of the first element whose key is strictly greater than target.
    // Returns sorted.size() if no key is greater.
    public static <T, K extends Comparable<? super K>> int upperBound(
            List<? extends T> sorted, Function<? super T, ? extends K> keyExtractor, K target) {
        int low = 0;
        int high = sorted.size();
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (keyExtractor.apply(sorted.get(middle)).compareTo(target) <= 0) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }

    // Tasks with a deadline between from and to, both inclusive.
    // The list must already be sorted by due date and must not contain tasks without a deadline.
    public static List<BaseTask> findDueBetween(List<BaseTask> sortedByDueDate, LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from must not be after to");
        }
        int start = lowerBound(sortedByDueDate, BaseTask::getDueDate, from);
        int end = upperBound(sortedByDueDate, BaseTask::getDueDate, to);
        return List.copyOf(sortedByDueDate.subList(start, end));
    }
}
