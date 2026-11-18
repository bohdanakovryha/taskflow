package com.taskflow.controller;

import com.taskflow.dto.TaskResponse;
import com.taskflow.exception.InvalidTaskStateException;
import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.TaskType;
import com.taskflow.service.TaskCompletionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskCompletionController.class)
class TaskCompletionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskCompletionService completionService;

    @Test
    void complete_returnsCompletedTask() throws Exception {
        TaskResponse response = new TaskResponse(1L, "Write tests", null, TaskType.PRACTICE, Status.DONE,
                Priority.HIGH, null, null, 1L, "Java Core", Set.of(), List.of());
        when(completionService.complete(1L)).thenReturn(response);

        mockMvc.perform(post("/api/tasks/1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void complete_notInReview_returns409() throws Exception {
        when(completionService.complete(1L))
                .thenThrow(new InvalidTaskStateException(Status.TODO, Status.DONE));

        mockMvc.perform(post("/api/tasks/1/complete"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cannot move task from TODO to DONE"));
    }
}
