package com.taskflow.service;

import com.taskflow.model.BaseTask;
import com.taskflow.model.Status;

import java.time.LocalDate;

/**
 * Answers deadline questions about tasks.
 */
public class DeadlineService {

    // A task is overdue when its deadline is in the past, and it is not DONE yet.
    // A task due today is not overdue yet.
    public boolean isOverdue(BaseTask task, LocalDate today) {
        LocalDate dueDate = task.getDueDate();
        return dueDate != null && dueDate.isBefore(today) && task.getStatus() != Status.DONE;
    }
}
