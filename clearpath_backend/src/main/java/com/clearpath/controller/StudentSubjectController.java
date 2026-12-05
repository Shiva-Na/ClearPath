
package com.clearpath.controller;

import com.clearpath.dto.response.ApiResponse;
import com.clearpath.dto.response.StudentAcademicProfileResponse;
import com.clearpath.dto.response.SubjectResponse;
import com.clearpath.service.StudentAcademicProfileService;
import com.clearpath.service.SubjectService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class StudentSubjectController {

    private final SubjectService subjectService;
    private final StudentAcademicProfileService profileService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getAllSubjects() {

        StudentAcademicProfileResponse profile =
                profileService.getAcademicProfile();

        List<SubjectResponse> subjects =
                subjectService.getSubjectsByBranch(profile.getBranch());

        ApiResponse<List<SubjectResponse>> response =
                ApiResponse.<List<SubjectResponse>>builder()
                        .success(true)
                        .message("Branch-wise subjects fetched successfully.")
                        .data(subjects)
                        .build();

        return ResponseEntity.ok(response);
    }
}
