package com.taskflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body of POST and PUT requests for skills.
 */
public record SkillRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description) {
}
