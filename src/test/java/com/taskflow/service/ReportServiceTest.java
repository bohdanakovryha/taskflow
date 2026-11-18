package com.taskflow.service;

import com.taskflow.entity.SkillEntity;
import com.taskflow.entity.TaskEntity;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.model.Status;
import com.taskflow.model.TaskType;
import com.taskflow.repository.SkillRepository;
import com.taskflow.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private TaskRepository taskRepository;

    private ReportService service;

    @BeforeEach
    void setUp() {
        service = new ReportService(skillRepository, taskRepository);
    }

    @Test
    void skillsProgress_countsDoneTasks() {
        SkillEntity java = new SkillEntity("Java", null);
        when(skillRepository.findAll(Sort.by("name"))).thenReturn(List.of(java));
        when(taskRepository.findBySkillId(java.getId())).thenReturn(List.of(
                task(Status.DONE), task(Status.TODO)));

        assertEquals(50, service.skillsProgress().get(0).percent());
    }

    @Test
    void skillProgress_unknownSkill_throwsNotFound() {
        when(skillRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.skillProgress(9L));
    }

    @Test
    void overdueCount_wrapsNumber() {
        when(taskRepository.countOverdue()).thenReturn(4L);

        assertEquals(4L, service.overdueCount().overdueTasks());
    }

    private static TaskEntity task(Status status) {
        TaskEntity task = new TaskEntity("Task", TaskType.PRACTICE, new SkillEntity("Java", null));
        task.setStatus(status);
        return task;
    }
}
