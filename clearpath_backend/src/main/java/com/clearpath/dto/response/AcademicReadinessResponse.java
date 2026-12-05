
package com.clearpath.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicReadinessResponse {

    // A descriptive index, not a statistical pass probability.
    private Double readinessIndex;

    // HIGH, MODERATE, or LOW
    private String readinessLevel;

    // AVAILABLE or NOT_ENOUGH_DATA
    private String dataStatus;

    // Explains the factors used in the assessment.
    private String explanation;
}
