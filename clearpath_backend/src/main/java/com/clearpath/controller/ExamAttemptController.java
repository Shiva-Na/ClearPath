package com.clearpath.controller;

import com.clearpath.dto.request.CreateExamAttemptRequest;
import com.clearpath.dto.response.ApiResponse;
import com.clearpath.dto.response.ExamAttemptResponse;
import com.clearpath.service.ExamAttemptService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/exam-attempts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ExamAttemptController {

    private final ExamAttemptService examAttemptService;

    @PostMapping
    public ResponseEntity<ApiResponse<ExamAttemptResponse>> createExamAttempt(
            @Valid @RequestBody CreateExamAttemptRequest request){

        ExamAttemptResponse examAttemptResponse =
                examAttemptService.createExamAttempt(request);

        ApiResponse<ExamAttemptResponse> response =
                ApiResponse.<ExamAttemptResponse>builder()
                        .success(true)
                        .message("Exam attempt recorded successfully.")
                        .data(examAttemptResponse)
                        .build();
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamAttemptResponse>>> getStudentExamAttempts() {

        List<ExamAttemptResponse> attempts =
                examAttemptService.getStudentExamAttempts();

        ApiResponse<List<ExamAttemptResponse>> response =
                ApiResponse.<List<ExamAttemptResponse>>builder()
                        .success(true)
                        .message("Exam attempts fetched successfully.")
                        .data(attempts)
                        .build();

        return ResponseEntity.ok(response);
    }
}
