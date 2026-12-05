package com.clearpath.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExamAttemptResponse {

    private Long id;
    private String subjectCode;
    private Integer attemptNumber;
    private Double totalMarks;
    private Boolean passed;
}