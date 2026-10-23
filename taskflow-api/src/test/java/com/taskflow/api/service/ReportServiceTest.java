package com.taskflow.api.service;

import com.taskflow.api.dto.SkillProgressResponse;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.repository.SkillRepository;
import com.taskflow.api.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    void skillsProgress_returnsRepositoryResult() {
        List<SkillProgressResponse> progress = List.of(new SkillProgressResponse(1L, "Java", 2L, 1L));
        when(skillRepository.findProgressForAllSkills()).thenReturn(progress);

        assertEquals(50, service.skillsProgress().get(0).percent());
    }

    @Test
    void skillProgress_unknownSkill_throwsNotFound() {
        when(skillRepository.findProgressForSkill(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.skillProgress(9L));
    }

    @Test
    void overdueCount_wrapsNumber() {
        when(taskRepository.countOverdue()).thenReturn(4L);

        assertEquals(4L, service.overdueCount().overdueTasks());
    }
}
