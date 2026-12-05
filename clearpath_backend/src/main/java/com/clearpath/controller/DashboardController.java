package com.clearpath.controller;

import com.clearpath.dto.response.ApiResponse;
import com.clearpath.dto.response.DashboardResponse;
import com.clearpath.service.DashboardService;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardResponse> getDashboardSummary() {

        DashboardResponse dashboard =
                dashboardService.getDashboardSummary();

        ApiResponse<DashboardResponse> response =
                ApiResponse.<DashboardResponse>builder()
                        .success(true)
                        .message("Dashboard loaded successfully")
                        .data(dashboard)
                        .build();

        return response;
    }
}
