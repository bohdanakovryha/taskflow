package com.taskflow.core.service.progress;

import com.taskflow.core.model.BaseTask;

// Calculates progress and remaining effort for one task type.
// Each task type (study, practice, project) has its own implementation.
public interface ProgressCalculator<T extends BaseTask> {

    // 0.0 means not started, 1.0 means finished.
    double progress(T task);

    // Estimated hours of work still left.
    int estimateHours(T task);
}
