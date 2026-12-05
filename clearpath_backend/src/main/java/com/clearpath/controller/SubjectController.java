package com.clearpath.controller;

import com.clearpath.dto.request.CreateSubjectRequest;

import com.clearpath.dto.response.ApiResponse;
import com.clearpath.dto.response.SubjectResponse;

import com.clearpath.service.SubjectService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SubjectController {

    private final SubjectService subjectService;

    @PostMapping
    public ResponseEntity<ApiResponse<SubjectResponse>> createSubject(
            @Valid @RequestBody CreateSubjectRequest request) {

        SubjectResponse subjectResponse = subjectService.createSubject(request);

        ApiResponse<SubjectResponse> response = ApiResponse.<SubjectResponse>builder()
                .success(true)
                .message("Subject created successfully.")
                .data(subjectResponse)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getAllSubjects() {

        List<SubjectResponse> subjects = subjectService.getAllSubjects();

        ApiResponse<List<SubjectResponse>> response =
                ApiResponse.<List<SubjectResponse>>builder()
                        .success(true)
                        .message("Subjects fetched successfully.")
                        .data(subjects)
                        .build();

        return ResponseEntity.ok(response);
    }
}
