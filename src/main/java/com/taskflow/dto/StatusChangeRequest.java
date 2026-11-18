package com.taskflow.dto;

import com.taskflow.model.Status;
import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(@NotNull Status status) {
}
