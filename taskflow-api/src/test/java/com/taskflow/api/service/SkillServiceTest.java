package com.taskflow.api.service;

import com.taskflow.api.dto.SkillRequest;
import com.taskflow.api.dto.SkillResponse;
import com.taskflow.api.entity.SkillEntity;
import com.taskflow.api.exception.ConflictException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.mapper.SkillMapper;
import com.taskflow.api.repository.SkillRepository;
import com.taskflow.api.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit test: repositories are Mockito mocks, so no database and no Spring context are needed.
@ExtendWith(MockitoExtension.class)
class SkillServiceTest {

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private TaskRepository taskRepository;

    private SkillService service;

    @BeforeEach
    void setUp() {
        service = new SkillService(skillRepository, taskRepository, new SkillMapper());
    }

    private static SkillEntity skillWithId(long id, String name) {
        SkillEntity skill = new SkillEntity(name, null);
        ReflectionTestUtils.setField(skill, "id", id);   // the id is normally set by the database
        return skill;
    }

    @Test
    void findAll_returnsSkillsSortedByName() {
        when(skillRepository.findAll(Sort.by("name")))
                .thenReturn(List.of(skillWithId(2, "Git"), skillWithId(1, "Java")));

        List<SkillResponse> skills = service.findAll();

        assertEquals(List.of("Git", "Java"), skills.stream().map(SkillResponse::name).toList());
    }

    @Test
    void create_newName_savesSkill() {
        when(skillRepository.existsByNameIgnoreCase("Java")).thenReturn(false);
        when(skillRepository.save(any(SkillEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SkillResponse response = service.create(new SkillRequest("Java", "Core"));

        assertEquals("Java", response.name());
        verify(skillRepository).save(any(SkillEntity.class));
    }

    @Test
    void create_duplicateName_throwsConflictAndDoesNotSave() {
        when(skillRepository.existsByNameIgnoreCase("Java")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(new SkillRequest("Java", null)));
        verify(skillRepository, never()).save(any());
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(skillRepository.findById(5L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.getById(5L));

        assertEquals("Skill with id 5 not found", ex.getMessage());
    }

    @Test
    void update_nameTakenByAnotherSkill_throwsConflict() {
        when(skillRepository.findById(1L)).thenReturn(Optional.of(skillWithId(1, "Java")));
        when(skillRepository.findByNameIgnoreCase("Git")).thenReturn(Optional.of(skillWithId(2, "Git")));

        assertThrows(ConflictException.class, () -> service.update(1L, new SkillRequest("Git", null)));
    }

    @Test
    void update_sameName_changesDescription() {
        SkillEntity java = skillWithId(1, "Java");
        when(skillRepository.findById(1L)).thenReturn(Optional.of(java));
        when(skillRepository.findByNameIgnoreCase("Java")).thenReturn(Optional.of(java));

        SkillResponse response = service.update(1L, new SkillRequest("Java", "Updated"));

        assertEquals("Updated", response.description());
    }

    @Test
    void delete_skillWithTasks_throwsConflict() {
        when(skillRepository.findById(1L)).thenReturn(Optional.of(skillWithId(1, "Java")));
        when(taskRepository.existsBySkillId(1L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.delete(1L));
        verify(skillRepository, never()).delete(any());
    }

    @Test
    void delete_skillWithoutTasks_deletes() {
        SkillEntity java = skillWithId(1, "Java");
        when(skillRepository.findById(1L)).thenReturn(Optional.of(java));
        when(taskRepository.existsBySkillId(1L)).thenReturn(false);

        service.delete(1L);

        verify(skillRepository).delete(java);
    }
}
