package com.taskflow.api.dto;

import com.taskflow.core.model.Status;
import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(@NotNull Status status) {
}
