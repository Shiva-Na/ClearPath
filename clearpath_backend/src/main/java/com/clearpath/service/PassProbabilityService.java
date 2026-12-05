
package com.clearpath.service;

import com.clearpath.dto.response.PassProbabilityResponse;
import com.clearpath.entity.PassProbabilityLevel;
import org.springframework.stereotype.Service;

@Service
public class PassProbabilityService {

    /**
     * Produces a transparent rule-based readiness estimate from the available
     * CGPA, latest recorded pass percentage and active backlog count.
     * This score is not a statistically calibrated probability.
     */
    public PassProbabilityResponse calculatePassProbability(
            double cgpa,
            double passPercentage,
            int activeBacklogs) {

        double boundedCgpa = Math.max(0.0, Math.min(10.0, cgpa));
        double boundedPassPercentage =
                Math.max(0.0, Math.min(100.0, passPercentage));

        int boundedBacklogs = Math.max(0, activeBacklogs);

        double cgpaScore = (boundedCgpa / 10.0) * 100.0;

        double backlogScore =
                Math.max(0.0, 100.0 - (boundedBacklogs * 15.0));

        double estimate = (cgpaScore * 0.40)
                + (boundedPassPercentage * 0.40)
                + (backlogScore * 0.20);

        double score = Math.round(estimate * 10.0) / 10.0;

        PassProbabilityLevel level;
        String assessment;

        if (score >= 85.0) {
            level = PassProbabilityLevel.VERY_HIGH;
            assessment = "Strong recorded academic indicators.";
        } else if (score >= 70.0) {
            level = PassProbabilityLevel.HIGH;
            assessment = "Good recorded indicators, with some areas to maintain.";
        } else if (score >= 55.0) {
            level = PassProbabilityLevel.MODERATE;
            assessment = "Moderate indicators; consistent preparation is recommended.";
        } else if (score >= 40.0) {
            level = PassProbabilityLevel.LOW;
            assessment = "The recorded indicators show that focused improvement is needed.";
        } else {
            level = PassProbabilityLevel.VERY_LOW;
            assessment = "The recorded indicators show substantial academic risk; prioritize active backlogs and exam preparation.";
        }

        String reason = assessment
                + " This is a rule-based estimate using CGPA (40%), latest recorded pass percentage (40%) and active backlogs (20%); it is not a statistically validated probability of passing a future exam.";

        return PassProbabilityResponse.builder()
                .probability(score)
                .probabilityLevel(level)
                .reason(reason)
                .build();
    }
}
