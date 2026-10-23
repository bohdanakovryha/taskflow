package com.taskflow.api.service;

import com.taskflow.api.dto.SkillRequest;
import com.taskflow.api.dto.SkillResponse;
import com.taskflow.api.entity.SkillEntity;
import com.taskflow.api.exception.ConflictException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.mapper.SkillMapper;
import com.taskflow.api.repository.SkillRepository;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// Business logic for skills. Dependencies come through the constructor (dependency injection).
// Read methods use a read-only transaction; methods that change data override it with @Transactional.
@Service
@Transactional(readOnly = true)
public class SkillService {

    private final SkillRepository skillRepository;
    private final TaskRepository taskRepository;
    private final SkillMapper mapper;

    public SkillService(SkillRepository skillRepository, TaskRepository taskRepository, SkillMapper mapper) {
        this.skillRepository = skillRepository;
        this.taskRepository = taskRepository;
        this.mapper = mapper;
    }

    public List<SkillResponse> findAll() {
        List<SkillResponse> result = new ArrayList<>();
        for (SkillEntity skill : skillRepository.findAll(Sort.by("name"))) {
            result.add(mapper.toResponse(skill));
        }
        return result;
    }

    public SkillResponse getById(Long id) {
        return mapper.toResponse(findSkill(id));
    }

    @Transactional
    public SkillResponse create(SkillRequest request) {
        if (skillRepository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("Skill '" + request.name() + "' already exists");
        }
        return mapper.toResponse(skillRepository.save(mapper.toEntity(request)));
    }

    @Transactional
    public SkillResponse update(Long id, SkillRequest request) {
        SkillEntity skill = findSkill(id);
        skillRepository.findByNameIgnoreCase(request.name())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ConflictException("Skill '" + request.name() + "' already exists");
                });
        mapper.updateEntity(skill, request);
        return mapper.toResponse(skill);
    }

    @Transactional
    public void delete(Long id) {
        SkillEntity skill = findSkill(id);
        if (taskRepository.existsBySkillId(id)) {
            throw new ConflictException("Skill " + id + " has tasks and cannot be deleted");
        }
        skillRepository.delete(skill);
    }

    private SkillEntity findSkill(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", id));
    }
}
