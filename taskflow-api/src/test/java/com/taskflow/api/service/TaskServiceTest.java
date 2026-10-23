package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequest;
import com.taskflow.api.dto.TaskResponse;
import com.taskflow.api.entity.ChecklistItemEntity;
import com.taskflow.api.entity.SkillEntity;
import com.taskflow.api.entity.TagEntity;
import com.taskflow.api.entity.TaskEntity;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.mapper.TaskMapper;
import com.taskflow.api.repository.SkillRepository;
import com.taskflow.api.repository.TagRepository;
import com.taskflow.api.repository.TaskRepository;
import com.taskflow.core.exception.InvalidTaskStateException;
import com.taskflow.core.model.Priority;
import com.taskflow.core.model.Status;
import com.taskflow.core.model.TaskType;
import com.taskflow.core.service.TaskStatusService;
import com.taskflow.core.service.TaskTagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit test of the task service. Repositories are mocks; the mapper and the core services are real objects.
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private TagRepository tagRepository;

    private TaskService service;
    private SkillEntity java;

    @BeforeEach
    void setUp() {
        service = new TaskService(taskRepository, skillRepository, tagRepository,
                new TaskMapper(), new TaskStatusService(), new TaskTagService());
        java = new SkillEntity("Java Core", null);
        ReflectionTestUtils.setField(java, "id", 1L);
    }

    private TaskRequest request(Set<String> tags) {
        return new TaskRequest("Write tests", null, TaskType.PRACTICE, null, null, 3, 1L, tags);
    }

    @Test
    void create_normalizesTagsAndCreatesOnlyMissingOnes() {
        when(skillRepository.findById(1L)).thenReturn(Optional.of(java));
        when(tagRepository.findByName("java")).thenReturn(Optional.of(new TagEntity("java")));
        when(tagRepository.findByName("spring")).thenReturn(Optional.empty());
        when(tagRepository.save(any(TagEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(taskRepository.save(any(TaskEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = service.create(request(Set.of(" Java ", "spring")));

        assertEquals(Set.of("java", "spring"), response.tags());
        assertEquals(Priority.MEDIUM, response.priority());
        assertEquals("Java Core", response.skillName());
        verify(tagRepository).save(argThat((TagEntity tag) -> "spring".equals(tag.getName())));
    }

    @Test
    void create_unknownSkill_throwsNotFoundAndDoesNotSave() {
        when(skillRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.create(request(Set.of())));
        verify(taskRepository, never()).save(any());
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    void findAll_withStatus_usesStatusQuery() {
        when(taskRepository.findByStatus(Status.TODO))
                .thenReturn(List.of(new TaskEntity("Task", TaskType.STUDY, java)));

        List<TaskResponse> tasks = service.findAll(Status.TODO, null);

        assertEquals(1, tasks.size());
        verify(taskRepository, never()).findAll();
    }

    @Test
    void changeStatus_allowedTransition_updatesTask() {
        TaskEntity task = new TaskEntity("Task", TaskType.STUDY, java);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponse response = service.changeStatus(1L, Status.IN_PROGRESS);

        assertEquals(Status.IN_PROGRESS, response.status());
    }

    @Test
    void changeStatus_forbiddenTransition_throwsAndKeepsStatus() {
        TaskEntity task = new TaskEntity("Task", TaskType.STUDY, java);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertThrows(InvalidTaskStateException.class, () -> service.changeStatus(1L, Status.DONE));
        assertEquals(Status.TODO, task.getStatus());
    }

    @Test
    void completeChecklistItem_marksItemDone() {
        TaskEntity task = new TaskEntity("Task", TaskType.PRACTICE, java);
        ChecklistItemEntity item = task.addChecklistItem("Step");
        ReflectionTestUtils.setField(item, "id", 10L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponse response = service.completeChecklistItem(1L, 10L);

        assertTrue(response.checklist().get(0).done());
    }

    @Test
    void completeChecklistItem_unknownItem_throwsNotFound() {
        TaskEntity task = new TaskEntity("Task", TaskType.PRACTICE, java);
        ReflectionTestUtils.setField(task.addChecklistItem("Step"), "id", 10L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertThrows(ResourceNotFoundException.class, () -> service.completeChecklistItem(1L, 99L));
    }

    @Test
    void update_changesFieldsAndSkill() {
        TaskEntity task = new TaskEntity("Old title", TaskType.STUDY, java);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(skillRepository.findById(1L)).thenReturn(Optional.of(java));

        TaskResponse response = service.update(1L,
                new TaskRequest("New title", "Details", TaskType.PRACTICE, Priority.HIGH, null, 5, 1L, null));

        assertEquals("New title", response.title());
        assertEquals(TaskType.PRACTICE, response.type());
        assertEquals(Priority.HIGH, response.priority());
        assertTrue(response.tags().isEmpty());
    }

    @Test
    void delete_existingTask_deletesIt() {
        TaskEntity task = new TaskEntity("Task", TaskType.STUDY, java);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        service.delete(1L);

        verify(taskRepository).delete(task);
    }

    @Test
    void addChecklistItem_appendsItem() {
        TaskEntity task = new TaskEntity("Task", TaskType.PRACTICE, java);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponse response = service.addChecklistItem(1L, "New step");

        assertEquals("New step", response.checklist().get(0).content());
        verify(taskRepository).flush();
    }
}
