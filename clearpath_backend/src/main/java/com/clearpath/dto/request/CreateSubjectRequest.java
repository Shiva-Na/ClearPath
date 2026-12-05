
package com.clearpath.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSubjectRequest {

    @NotBlank
    private String subjectCode;

    @NotBlank
    private String subjectName;

    @NotBlank
    private String branch;

    @NotNull
    @Min(1)
    private Integer semester;

    @NotNull
    @Min(1)
    private Integer credits;
}
