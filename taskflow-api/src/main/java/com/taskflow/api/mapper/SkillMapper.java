package com.taskflow.api.mapper;

import com.taskflow.api.dto.SkillRequest;
import com.taskflow.api.dto.SkillResponse;
import com.taskflow.api.entity.SkillEntity;
import org.springframework.stereotype.Component;

// Converts between skill entities and DTOs. Entities never leave the service layer.
@Component
public class SkillMapper {

    public SkillResponse toResponse(SkillEntity skill) {
        return new SkillResponse(skill.getId(), skill.getName(), skill.getDescription());
    }

    public SkillEntity toEntity(SkillRequest request) {
        return new SkillEntity(request.name(), request.description());
    }

    public void updateEntity(SkillEntity skill, SkillRequest request) {
        skill.setName(request.name());
        skill.setDescription(request.description());
    }
}
