package com.clearpath.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBacklogRequest {

    @NotNull
    private Long subjectId;

    @NotNull
    @Min(1)
    private Integer totalAttempts;

    @NotNull
    private Boolean active;
}