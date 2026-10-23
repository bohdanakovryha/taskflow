package com.taskflow.api.dto;

import com.taskflow.core.model.Status;

public record StatusChangeRequest(Status status) {
}
