package com.taskflow.core.strategy;

import com.taskflow.core.algorithm.TaskComparators;
import com.taskflow.core.model.BaseTask;

import java.util.Comparator;

// Higher priority first, then earliest deadline.
public class PriorityFirstStrategy implements PrioritizationStrategy {

    @Override
    public String name() {
        return "priority";
    }

    @Override
    public Comparator<BaseTask> comparator() {
        return TaskComparators.BY_PRIORITY_DESC
                .thenComparing(TaskComparators.BY_DUE_DATE)
                .thenComparing(TaskComparators.BY_ID);
    }
}
