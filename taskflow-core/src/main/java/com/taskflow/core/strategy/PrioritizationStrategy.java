package com.taskflow.core.strategy;

import com.taskflow.core.model.BaseTask;

import java.util.Comparator;

// A rule that decides which task is more urgent.
// NextTaskPlanner works with any strategy, so a new rule is just a new class.
public interface PrioritizationStrategy {

    // Short name, e.g. "deadline".
    String name();

    // Ordering where the most urgent task comes first.
    Comparator<BaseTask> comparator();
}
