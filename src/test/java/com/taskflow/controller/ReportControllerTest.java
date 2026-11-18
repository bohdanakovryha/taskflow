package com.taskflow.controller;

import com.taskflow.dto.OverdueCountResponse;
import com.taskflow.dto.SkillProgressResponse;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;

    @Test
    void skillsProgress_returnsPercent() throws Exception {
        when(reportService.skillsProgress())
                .thenReturn(List.of(new SkillProgressResponse(1L, "Java", 4L, 1L)));

        mockMvc.perform(get("/api/reports/skills-progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].percent").value(25));
    }

    @Test
    void skillProgress_returnsPercent() throws Exception {
        when(reportService.skillProgress(1L))
                .thenReturn(new SkillProgressResponse(1L, "Java", 4L, 1L));

        mockMvc.perform(get("/api/reports/skills/1/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.percent").value(25));
    }

    @Test
    void skillProgress_unknownSkill_returns404() throws Exception {
        when(reportService.skillProgress(9L)).thenThrow(new ResourceNotFoundException("Skill", 9L));

        mockMvc.perform(get("/api/reports/skills/9/progress"))
                .andExpect(status().isNotFound());
    }

    @Test
    void overdueCount_returnsNumber() throws Exception {
        when(reportService.overdueCount()).thenReturn(new OverdueCountResponse(3));

        mockMvc.perform(get("/api/reports/overdue-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdueTasks").value(3));
    }
}
