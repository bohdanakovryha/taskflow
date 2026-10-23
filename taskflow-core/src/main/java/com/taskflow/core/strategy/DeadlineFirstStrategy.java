package com.taskflow.core.strategy;

import com.taskflow.core.algorithm.TaskComparators;
import com.taskflow.core.model.BaseTask;

import java.util.Comparator;

// Earliest deadline first, then higher priority.
public class DeadlineFirstStrategy implements PrioritizationStrategy {

    @Override
    public String name() {
        return "deadline";
    }

    @Override
    public Comparator<BaseTask> comparator() {
        return TaskComparators.BY_DUE_DATE
                .thenComparing(TaskComparators.BY_PRIORITY_DESC)
                .thenComparing(TaskComparators.BY_ID);
    }
}
