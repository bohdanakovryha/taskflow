package com.taskflow.core.service.progress;

import com.taskflow.core.TestData;
import com.taskflow.core.model.BaseTask;
import com.taskflow.core.model.PracticeTask;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.StudyTask;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Checks that every BaseTask subclass, in every status, keeps the same contract:
// progress within [0, 1] and non-negative remaining hours.
class ProgressContractTest {

    private final TaskProgressService service = new TaskProgressService();

    @Test
    void everyTaskType_respectsProgressContract() {
        StudyTask study = TestData.studyTask(1L, 3);
        service.readChapter(study);
        PracticeTask practice = TestData.practiceTask(2L);
        service.addChecklistItem(practice, "Step");
        List<BaseTask> tasks = List.of(study, practice, TestData.projectTask(3L, 5));

        for (BaseTask task : tasks) {
            for (Status status : Status.values()) {
                task.setStatus(status);
                double progress = service.progress(task);
                assertTrue(progress >= 0.0 && progress <= 1.0, task + " progress " + progress);
                assertTrue(service.estimateHours(task) >= 0, task + " has negative hours");
            }
        }
    }
}
