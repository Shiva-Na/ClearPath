
package com.clearpath.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BacklogPriorityResponse {

    private Long subjectId;

    private String subjectCode;

    private String subjectName;

    private Integer semester;

    private Integer credits;

    private Integer totalAttempts;

    private Integer backlogAgeDays;

    private Integer priorityScore;

    private String priority;

    private String reason;
}
