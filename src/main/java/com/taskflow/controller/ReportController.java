package com.taskflow.controller;

import com.taskflow.dto.OverdueCountResponse;
import com.taskflow.dto.SkillProgressResponse;
import com.taskflow.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only reports.
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/skills-progress")
    public ResponseEntity<List<SkillProgressResponse>> skillsProgress() {
        return ResponseEntity.ok(reportService.skillsProgress());
    }

    @GetMapping("/skills/{id}/progress")
    public ResponseEntity<SkillProgressResponse> skillProgress(@PathVariable("id") Long id) {
        return ResponseEntity.ok(reportService.skillProgress(id));
    }

    @GetMapping("/overdue-count")
    public ResponseEntity<OverdueCountResponse> overdueCount() {
        return ResponseEntity.ok(reportService.overdueCount());
    }
}
