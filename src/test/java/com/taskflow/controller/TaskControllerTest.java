package com.taskflow.controller;

import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.service.TaskService;
import com.taskflow.exception.InvalidTaskStateException;
import com.taskflow.model.Priority;
import com.taskflow.model.Status;
import com.taskflow.model.TaskType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Web layer test: only the controller, JSON conversion, validation and the exception handler are started.
// The service is replaced with a Mockito mock.
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    private static final String VALID_TASK = """
            {
              "title": "Write tests",
              "type": "PRACTICE",
              "priority": "HIGH",
              "skillId": 1,
              "tags": ["java"]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    private static TaskResponse response(long id, Status status) {
        return new TaskResponse(id, "Write tests", null, TaskType.PRACTICE, status, Priority.HIGH,
                null, null, 1L, "Java Core", Set.of("java"), List.of());
    }

    @Test
    void create_validRequest_returns201WithLocation() throws Exception {
        when(taskService.create(any(TaskRequest.class))).thenReturn(response(7L, Status.TODO));

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(VALID_TASK))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/tasks/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.status").value("TODO"));
    }

    @Test
    void create_invalidRequest_returns400WithFieldErrors() throws Exception {
        String invalid = """
                { "title": " ", "type": "PRACTICE" }
                """;

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.skillId").exists());

        verify(taskService, never()).create(any());
    }

    @Test
    void create_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{ not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getById_returnsTask() throws Exception {
        when(taskService.getById(1L)).thenReturn(response(1L, Status.TODO));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getById_missingTask_returns404() throws Exception {
        when(taskService.getById(99L)).thenThrow(new ResourceNotFoundException("Task", 99L));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Task with id 99 not found"));
    }

    @Test
    void update_validRequest_returnsUpdatedTask() throws Exception {
        when(taskService.update(eq(1L), any(TaskRequest.class))).thenReturn(response(1L, Status.TODO));

        mockMvc.perform(put("/api/tasks/1").contentType(MediaType.APPLICATION_JSON).content(VALID_TASK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());

        verify(taskService).delete(1L);
    }

    @Test
    void findAll_passesFiltersToService() throws Exception {
        when(taskService.findAll(Status.TODO, 1L)).thenReturn(List.of(response(1L, Status.TODO)));

        mockMvc.perform(get("/api/tasks").param("status", "TODO").param("skillId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void findAll_unknownStatus_returns400() throws Exception {
        mockMvc.perform(get("/api/tasks").param("status", "WRONG"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changeStatus_validTransition_returnsUpdatedTask() throws Exception {
        when(taskService.changeStatus(1L, Status.IN_PROGRESS)).thenReturn(response(1L, Status.IN_PROGRESS));

        mockMvc.perform(patch("/api/tasks/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void changeStatus_forbiddenTransition_returns409() throws Exception {
        when(taskService.changeStatus(1L, Status.DONE))
                .thenThrow(new InvalidTaskStateException(Status.TODO, Status.DONE));

        mockMvc.perform(patch("/api/tasks/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"DONE\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cannot move task from TODO to DONE"));
    }

    @Test
    void addChecklistItem_validContent_returns201WithTask() throws Exception {
        when(taskService.addChecklistItem(1L, "Write tests")).thenReturn(response(1L, Status.TODO));

        mockMvc.perform(post("/api/tasks/1/checklist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Write tests\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void addChecklistItem_blankContent_returns400() throws Exception {
        mockMvc.perform(post("/api/tasks/1/checklist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.content").exists());
    }

    @Test
    void completeChecklistItem_returnsUpdatedTask() throws Exception {
        when(taskService.completeChecklistItem(1L, 2L)).thenReturn(response(1L, Status.TODO));

        mockMvc.perform(patch("/api/tasks/1/checklist/2/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}
