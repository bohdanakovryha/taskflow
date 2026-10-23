package com.taskflow.api.controller;

import com.taskflow.api.dto.OverdueCountResponse;
import com.taskflow.api.dto.SkillProgressResponse;
import com.taskflow.api.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Read-only reports.
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/skills-progress")
    public List<SkillProgressResponse> skillsProgress() {
        return reportService.skillsProgress();
    }

    @GetMapping("/skills/{id}/progress")
    public SkillProgressResponse skillProgress(@PathVariable("id") Long id) {
        return reportService.skillProgress(id);
    }

    @GetMapping("/overdue-count")
    public OverdueCountResponse overdueCount() {
        return reportService.overdueCount();
    }
}
