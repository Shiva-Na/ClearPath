package com.clearpath.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateStudentAcademicProfileRequest {

    @NotBlank
    private String branch;

    @NotNull
    @Min(1)
    @Max(8)
    private Integer currentSemester;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private Double cgpa;
}