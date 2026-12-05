package com.clearpath.dto.response;

import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class WeakSubjectResponse {

    private String subjectName;

    private Integer semester;

    private Integer attempts;

    private Double latestMarks;

    private Double highestMarks;

    private Double improvement;
}
