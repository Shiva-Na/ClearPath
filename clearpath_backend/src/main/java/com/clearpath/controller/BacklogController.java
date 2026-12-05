package com.clearpath.controller;

import com.clearpath.dto.request.CreateBacklogRequest;
import com.clearpath.dto.response.ApiResponse;
import com.clearpath.dto.response.BacklogResponse;
import com.clearpath.service.BacklogService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/student/backlogs")
@SecurityRequirement(name = "bearerAuth")
public class BacklogController {

    private final BacklogService backlogService;

    @PostMapping
    public ResponseEntity<ApiResponse<BacklogResponse>> createBacklog(
            @Valid @RequestBody CreateBacklogRequest request){

        BacklogResponse backlogResponse =
                backlogService.createBacklog(request);

        ApiResponse<BacklogResponse> response =
                ApiResponse.<BacklogResponse>builder()
                        .success(true)
                        .message("Backlog created successfully.")
                        .data(backlogResponse)
                        .build();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<BacklogResponse>>> getStudentBacklogs() {

        List<BacklogResponse> backlogs =
                backlogService.getStudentBacklogs();

        ApiResponse<List<BacklogResponse>> response =
                ApiResponse.<List<BacklogResponse>>builder()
                        .success(true)
                        .message("Backlogs fetched successfully.")
                        .data(backlogs)
                        .build();

        return ResponseEntity.ok(response);
    }
}
