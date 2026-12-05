package com.clearpath.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentAcademicProfileResponse {

    private Long id;
    private String branch;
    private Integer currentSemester;
    private Double cgpa;
}