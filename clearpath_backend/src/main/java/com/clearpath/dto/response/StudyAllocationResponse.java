
package com.clearpath.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyAllocationResponse {

    private String subjectName;
    private Integer recommendedHoursPerWeek;
    private String priority;
    private String reason;
}
