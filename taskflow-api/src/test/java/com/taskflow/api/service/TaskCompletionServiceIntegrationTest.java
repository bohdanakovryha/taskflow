package com.taskflow.api.service;

import com.taskflow.api.dto.TaskResponse;
import com.taskflow.api.entity.SkillEntity;
import com.taskflow.api.entity.TaskEntity;
import com.taskflow.api.repository.SkillRepository;
import com.taskflow.api.repository.TaskRepository;
import com.taskflow.core.exception.InvalidTaskStateException;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.TaskType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Integration test with the full Spring context and H2.
// The test itself is NOT transactional, so every service call commits or rolls back for real.
@SpringBootTest
@ActiveProfiles("test")
class TaskCompletionServiceIntegrationTest {

    @Autowired
    private TaskCompletionService completionService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private SkillRepository skillRepository;

    private Long taskId;

    @BeforeEach
    void setUp() {
        SkillEntity skill = skillRepository.save(new SkillEntity("Testing", null));
        TaskEntity task = new TaskEntity("Write tests", TaskType.PRACTICE, skill);
        task.addChecklistItem("Unit tests");
        task.addChecklistItem("Integration test");
        taskId = taskRepository.save(task).getId();
    }

    @AfterEach
    void tearDown() {
        taskRepository.deleteAll();
        skillRepository.deleteAll();
    }

    @Test
    void complete_taskNotInReview_rollsBackChecklistChanges() {
        assertThrows(InvalidTaskStateException.class, () -> completionService.complete(taskId));

        assertEquals(0L, taskRepository.countDoneChecklistItems(taskId));
        assertEquals(Status.TODO, taskRepository.findById(taskId).orElseThrow().getStatus());
    }

    @Test
    void complete_taskInReview_completesTaskAndChecklist() {
        taskService.changeStatus(taskId, Status.IN_PROGRESS);
        taskService.changeStatus(taskId, Status.IN_REVIEW);

        TaskResponse response = completionService.complete(taskId);

        assertEquals(Status.DONE, response.status());
        assertEquals(2L, taskRepository.countDoneChecklistItems(taskId));
    }
}
