package com.clearpath.service;

import com.clearpath.dto.response.WeakSubjectResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationService {

    public List<String> generateRecommendations(Double cgpa, Double passPercentage,
                                                int activeBacklogs,
                                                List<WeakSubjectResponse> weakSubjects) {
        List<String> recommendations = new ArrayList<>();

        if (activeBacklogs > 0) {
            recommendations.add("Prioritize the " + activeBacklogs + " active backlog(s), starting with the highest-priority subjects in the recovery roadmap.");
        }
        if (weakSubjects != null && !weakSubjects.isEmpty()) {
            String names = weakSubjects.stream().limit(3)
                    .map(WeakSubjectResponse::getSubjectName)
                    .filter(name -> name != null && !name.isBlank())
                    .reduce((a, b) -> a + ", " + b).orElse("identified weak subjects");
            recommendations.add("Give focused revision to: " + names + ". Review previous mistakes and practise subject-wise questions.");
        }
        if (cgpa != null && cgpa < 6.5) {
            recommendations.add("Your recorded CGPA is below 6.5. Focus on consistent performance in current-semester subjects.");
        }
        if (passPercentage != null && passPercentage < 65.0) {
            recommendations.add("Your latest recorded pass percentage is below 65%. Identify the topics causing failures and revise them systematically.");
        }
        if (recommendations.isEmpty()) {
            recommendations.add("Continue regular revision and update your academic records after each examination so that future analysis reflects your latest performance.");
        }
        return recommendations;
    }
}
