package com.clearpath.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectResponse {

    private long id;
    private String subjectCode;
    private String subjectName;
    private Integer semester;
    private Integer credits;

}
