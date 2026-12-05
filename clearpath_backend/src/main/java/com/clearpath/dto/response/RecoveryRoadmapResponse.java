
package com.clearpath.dto.response;

import com.clearpath.entity.RecoveryDifficulty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecoveryRoadmapResponse {

    // New roadmap fields
    private Integer totalActiveBacklogs;

    private Integer totalBacklogCredits;

    private Integer estimatedRecoveryCycles;

    private Integer recommendedSubjectsPerCycle;

    private List<BacklogPriorityResponse> prioritizedSubjects;

    private List<String> assumptions;

    private String dataStatus;

    // Existing fields retained temporarily for compatibility
    private Integer estimatedSemesters;

    private Integer recommendedSubjectsPerSemester;

    private Integer targetStudyHoursPerWeek;

    private RecoveryDifficulty recoveryDifficulty;

    private String strategy;
}
