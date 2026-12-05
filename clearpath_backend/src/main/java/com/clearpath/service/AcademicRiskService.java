package com.clearpath.service;

import com.clearpath.dto.response.AcademicRiskAssessment;
import com.clearpath.entity.AcademicRiskLevel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AcademicRiskService {

    public AcademicRiskAssessment evaluateRisk(Double cgpa, Double passPercentage, int activeBacklogs) {
        List<String> reasons = new ArrayList<>();
        int severeIndicators = 0;
        int moderateIndicators = 0;

        if (cgpa != null) {
            if (cgpa < 5.0) { severeIndicators++; reasons.add("CGPA is below 5.0"); }
            else if (cgpa < 6.5) { moderateIndicators++; reasons.add("CGPA is below 6.5"); }
        }
        if (passPercentage != null) {
            if (passPercentage < 50.0) { severeIndicators++; reasons.add("Recorded pass percentage is below 50%"); }
            else if (passPercentage < 65.0) { moderateIndicators++; reasons.add("Recorded pass percentage is below 65%"); }
        }
        if (activeBacklogs >= 5) { severeIndicators++; reasons.add(activeBacklogs + " active backlogs are recorded"); }
        else if (activeBacklogs >= 3) { moderateIndicators += 2; reasons.add(activeBacklogs + " active backlogs are recorded"); }
        else if (activeBacklogs > 0) { moderateIndicators++; reasons.add(activeBacklogs + " active backlog(s) require attention"); }

        if (cgpa == null && passPercentage == null && activeBacklogs == 0) return null;

        AcademicRiskLevel level;
        if (severeIndicators >= 2 || activeBacklogs >= 7) level = AcademicRiskLevel.CRITICAL;
        else if (severeIndicators == 1 || moderateIndicators >= 2) level = AcademicRiskLevel.HIGH;
        else if (moderateIndicators == 1) level = AcademicRiskLevel.MODERATE;
        else level = AcademicRiskLevel.LOW;

        if (reasons.isEmpty()) reasons.add("No significant risk indicators were found in the available records");
        return AcademicRiskAssessment.builder()
                .riskLevel(level)
                .riskReason(String.join("; ", reasons))
                .build();
    }
}
