package com.taskflow.api.service;

import com.taskflow.api.dto.OverdueCountResponse;
import com.taskflow.api.dto.SkillProgressResponse;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.repository.SkillRepository;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Read-only reports built with custom queries.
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
        return skillRepository.findProgressForAllSkills();
    }

    public SkillProgressResponse skillProgress(Long skillId) {
        return skillRepository.findProgressForSkill(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", skillId));
    }

    public OverdueCountResponse overdueCount() {
        return new OverdueCountResponse(taskRepository.countOverdue());
    }
}
