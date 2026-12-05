package com.clearpath.controller;

import com.clearpath.dto.response.AcademicAnalyticsResponse;
import com.clearpath.dto.response.ApiResponse;
import com.clearpath.service.AcademicAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class AcademicAnalyticsController {

    private final AcademicAnalyticsService academicAnalyticsService;

    @GetMapping
    public ResponseEntity<ApiResponse<AcademicAnalyticsResponse>> getAcademicAnalytics() {

        AcademicAnalyticsResponse response =
                academicAnalyticsService.getStudentAnalytics();

        return ResponseEntity.ok(
                ApiResponse.<AcademicAnalyticsResponse>builder()
                        .success(true)
                        .message("Academic analytics fetched successfully.")
                        .data(response)
                        .build()
        );
    }

}