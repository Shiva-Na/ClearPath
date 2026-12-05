package com.clearpath.controller;

import com.clearpath.dto.request.CreateStudentAcademicProfileRequest;
import com.clearpath.dto.response.ApiResponse;
import com.clearpath.dto.response.StudentAcademicProfileResponse;
import com.clearpath.service.StudentAcademicProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/profile")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class StudentAcademicProfileController {

    private final StudentAcademicProfileService studentAcademicProfileService;

    @PostMapping
    public ResponseEntity<ApiResponse<StudentAcademicProfileResponse>>
    createAcademicProfile(
            @Valid @RequestBody CreateStudentAcademicProfileRequest request) {

        StudentAcademicProfileResponse profileResponse =
                studentAcademicProfileService.createAcademicProfile(request);

        ApiResponse<StudentAcademicProfileResponse> response =
                ApiResponse.<StudentAcademicProfileResponse>builder()
                        .success(true)
                        .message("Academic profile created successfully.")
                        .data(profileResponse)
                        .build();



        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<StudentAcademicProfileResponse>>
    getAcademicProfile() {

        StudentAcademicProfileResponse profileResponse =
                studentAcademicProfileService.getAcademicProfile();

        ApiResponse<StudentAcademicProfileResponse> response =
                ApiResponse.<StudentAcademicProfileResponse>builder()
                        .success(true)
                        .message("Academic profile fetched successfully.")
                        .data(profileResponse)
                        .build();

        return ResponseEntity.ok(response);
    }
}