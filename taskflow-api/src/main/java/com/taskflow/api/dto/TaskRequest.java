package com.taskflow.api.dto;

import com.taskflow.core.model.Priority;
import com.taskflow.core.model.TaskType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

// Body of POST and PUT requests for tasks. priority is optional (MEDIUM by default).
public record TaskRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @NotNull TaskType type,
        Priority priority,
        @FutureOrPresent LocalDate dueDate,
        @Min(0) @Max(500) Integer estimateHours,
        @NotNull @Positive Long skillId,
        @Size(max = 10) Set<@NotBlank @Size(max = 50) String> tags) {
}
