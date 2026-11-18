package com.taskflow.controller;

import com.taskflow.dto.SkillRequest;
import com.taskflow.dto.SkillResponse;
import com.taskflow.exception.ConflictException;
import com.taskflow.service.SkillService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SkillController.class)
class SkillControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SkillService skillService;

    @Test
    void findAll_returnsSkills() throws Exception {
        when(skillService.findAll()).thenReturn(List.of(new SkillResponse(1L, "Java", null)));

        mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Java"));
    }

    @Test
    void getById_returnsSkill() throws Exception {
        when(skillService.getById(1L)).thenReturn(new SkillResponse(1L, "Java", "Core"));

        mockMvc.perform(get("/api/skills/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Java"));
    }

    @Test
    void create_validRequest_returns201WithLocation() throws Exception {
        when(skillService.create(any(SkillRequest.class))).thenReturn(new SkillResponse(5L, "Java", null));

        mockMvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"Java\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/skills/5"))
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void create_duplicate_returns409() throws Exception {
        when(skillService.create(any(SkillRequest.class))).thenThrow(new ConflictException("Skill 'Java' already exists"));

        mockMvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"Java\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Skill 'Java' already exists"));
    }

    @Test
    void create_tooLongName_returns400() throws Exception {
        String body = "{\"name\": \"" + "x".repeat(101) + "\"}";

        mockMvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void update_returnsUpdatedSkill() throws Exception {
        when(skillService.update(any(Long.class), any(SkillRequest.class)))
                .thenReturn(new SkillResponse(1L, "Java", "Updated"));

        mockMvc.perform(put("/api/skills/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Java\", \"description\": \"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated"));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/skills/1"))
                .andExpect(status().isNoContent());

        verify(skillService).delete(1L);
    }
}
