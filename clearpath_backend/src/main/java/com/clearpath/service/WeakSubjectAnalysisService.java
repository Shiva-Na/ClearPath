package com.clearpath.service;

import com.clearpath.dto.response.WeakSubjectResponse;
import com.clearpath.entity.ExamAttempt;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class WeakSubjectAnalysisService {

    /** Uses the already-loaded attempts from AcademicAnalyticsService. */
    public List<WeakSubjectResponse> analyze(List<ExamAttempt> attempts) {
        Map<Long, List<ExamAttempt>> grouped = new HashMap<>();
        if (attempts == null) return List.of();

        for (ExamAttempt attempt : attempts) {
            if (attempt == null || attempt.getSubject() == null || attempt.getSubject().getId() == null) continue;
            grouped.computeIfAbsent(attempt.getSubject().getId(), key -> new ArrayList<>()).add(attempt);
        }

        List<WeakSubjectResponse> result = new ArrayList<>();
        Comparator<ExamAttempt> order = Comparator
                .comparing(ExamAttempt::getAttemptNumber, Comparator.nullsFirst(Integer::compareTo))
                .thenComparing(ExamAttempt::getId, Comparator.nullsFirst(Long::compareTo));

        for (List<ExamAttempt> subjectAttempts : grouped.values()) {
            subjectAttempts.sort(order);
            ExamAttempt first = subjectAttempts.get(0);
            ExamAttempt latest = subjectAttempts.get(subjectAttempts.size() - 1);

            // A subject is weak when its latest recorded outcome is explicitly a failure.
            // We do not infer failure from marks because the entity has no maximum-marks field.
            if (!Boolean.FALSE.equals(latest.getPassed())) continue;

            Double firstMarks = first.getTotalMarks();
            Double latestMarks = latest.getTotalMarks();
            Double improvement = firstMarks != null && latestMarks != null
                    ? latestMarks - firstMarks : null;
            Double highestMarks = subjectAttempts.stream()
                    .map(ExamAttempt::getTotalMarks)
                    .filter(Objects::nonNull)
                    .max(Double::compareTo)
                    .orElse(null);

            result.add(WeakSubjectResponse.builder()
                    .subjectName(latest.getSubject().getSubjectName())
                    .semester(latest.getSubject().getSemester())
                    .attempts(subjectAttempts.size())
                    .latestMarks(latestMarks)
                    .highestMarks(highestMarks)
                    .improvement(improvement)
                    .build());
        }

        result.sort(Comparator.comparing(WeakSubjectResponse::getLatestMarks,
                Comparator.nullsLast(Double::compareTo)));
        return result;
    }
}
