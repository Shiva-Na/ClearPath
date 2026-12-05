package com.clearpath.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateExamAttemptRequest {

    @NotNull
    private Long subjectId;

    @NotNull
    @Min(1)
    private Integer attemptNumber;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("20.0")
    private Double internalMarks;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("80.0")
    private Double externalMarks;
}