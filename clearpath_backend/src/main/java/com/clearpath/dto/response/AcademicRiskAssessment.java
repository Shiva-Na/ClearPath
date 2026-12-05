package com.clearpath.dto.response;

import com.clearpath.entity.AcademicRiskLevel;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AcademicRiskAssessment {

    private AcademicRiskLevel riskLevel;

    private String riskReason;

}