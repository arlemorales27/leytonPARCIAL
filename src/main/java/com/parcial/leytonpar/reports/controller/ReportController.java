package com.parcial.leytonpar.reports.controller;

import com.parcial.leytonpar.reports.dto.ReportDTO;
import com.parcial.leytonpar.reports.service.ReportService;
import com.parcial.leytonpar.shared.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ReportDTO>> summary() {
        return ResponseEntity.ok(ApiResponse.ok("Report generated successfully", reportService.getSummary()));
    }
}
