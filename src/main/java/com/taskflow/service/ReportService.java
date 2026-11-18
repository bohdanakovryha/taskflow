package com.taskflow.service;

import com.taskflow.dto.OverdueCountResponse;
import com.taskflow.dto.SkillProgressResponse;
import com.taskflow.entity.SkillEntity;
import com.taskflow.entity.TaskEntity;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.model.Status;
import com.taskflow.repository.SkillRepository;
import com.taskflow.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Read-only reports built with custom queries.
 */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private final SkillRepository skillRepository;
    private final TaskRepository taskRepository;

    public ReportService(SkillRepository skillRepository, TaskRepository taskRepository) {
        this.skillRepository = skillRepository;
        this.taskRepository = taskRepository;
    }

    public List<SkillProgressResponse> skillsProgress() {
        List<SkillProgressResponse> result = new ArrayList<>();
        for (SkillEntity skill : skillRepository.findAll(Sort.by("name"))) {
            result.add(progressOf(skill));
        }
        return result;
    }

    public SkillProgressResponse skillProgress(Long skillId) {
        SkillEntity skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", skillId));
        return progressOf(skill);
    }

    // Counts a skill's tasks in Java instead of a SQL aggregate: one extra query per skill,
    // but far simpler to read, and the number of skills is always small.
    private SkillProgressResponse progressOf(SkillEntity skill) {
        List<TaskEntity> tasks = taskRepository.findBySkillId(skill.getId());
        long done = tasks.stream().filter(task -> task.getStatus() == Status.DONE).count();
        return new SkillProgressResponse(skill.getId(), skill.getName(), (long) tasks.size(), done);
    }

    public OverdueCountResponse overdueCount() {
        return new OverdueCountResponse(taskRepository.countOverdue());
    }
}
