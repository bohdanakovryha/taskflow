package com.taskflow.core.algorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

// Sorting algorithms implemented by hand to show how they work.
// In production code use List.sort, which is also a stable O(n log n) sort (TimSort).
public final class Sorting {

    private Sorting() {
    }

    // Merge sort: splits the list in halves, sorts each half recursively and merges them.
    // Time O(n log n), extra memory O(n). The sort is stable: equal elements keep their order.
    // The input list is not changed; a new sorted list is returned.
    public static <T> List<T> mergeSort(List<? extends T> items, Comparator<? super T> comparator) {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");
        if (items.size() <= 1) {
            return new ArrayList<>(items);
        }
        int middle = items.size() / 2;
        List<T> left = mergeSort(items.subList(0, middle), comparator);
        List<T> right = mergeSort(items.subList(middle, items.size()), comparator);
        return merge(left, right, comparator);
    }

    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<? super T> comparator) {
        List<T> result = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;
        while (i < left.size() && j < right.size()) {
            // "<= 0" takes the left element first when they are equal, which keeps the sort stable
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size()) {
            result.add(left.get(i++));
        }
        while (j < right.size()) {
            result.add(right.get(j++));
        }
        return result;
    }
}
