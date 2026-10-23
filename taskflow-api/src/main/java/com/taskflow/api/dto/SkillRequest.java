package com.taskflow.api.dto;

// Body of POST and PUT requests for skills.
public record SkillRequest(String name, String description) {
}
