package com.clearpath.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class BacklogResponse {

    private Long id;
    private String subjectCode;
    private String subjectName;
    private Integer totalAttempts;
    private Boolean active;
    private LocalDate backlogCreatedDate;
    private LocalDate backlogClearedDate;
}