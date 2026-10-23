package com.taskflow.core.algorithm;

import com.taskflow.core.model.BaseTask;

import java.util.Comparator;

// Ready-made orderings for tasks. Combine them with thenComparing.
public final class TaskComparators {

    // Earliest deadline first; tasks without a deadline go last.
    public static final Comparator<BaseTask> BY_DUE_DATE =
            Comparator.comparing(BaseTask::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()));

    // Most important first: CRITICAL, HIGH, MEDIUM, LOW.
    public static final Comparator<BaseTask> BY_PRIORITY_DESC =
            Comparator.comparing((BaseTask task) -> task.getPriority().getWeight()).reversed();

    // Alphabetical, ignoring case.
    public static final Comparator<BaseTask> BY_TITLE =
            Comparator.comparing(BaseTask::getTitle, String.CASE_INSENSITIVE_ORDER);

    // Lower id first; useful as the last tie-breaker.
    public static final Comparator<BaseTask> BY_ID = Comparator.comparing(BaseTask::getId);

    private TaskComparators() {
    }
}
