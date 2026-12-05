
package com.clearpath.service;

import com.clearpath.dto.request.CreateSubjectRequest;
import com.clearpath.dto.response.SubjectResponse;
import com.clearpath.entity.Subject;
import com.clearpath.exception.DuplicateSubjectException;
import com.clearpath.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectResponse createSubject(CreateSubjectRequest request) {

        if (subjectRepository.existsBySubjectCode(request.getSubjectCode())) {
            throw new DuplicateSubjectException();
        }

        Subject subject = Subject.builder()
                .subjectCode(request.getSubjectCode())
                .subjectName(request.getSubjectName())
                .branch(request.getBranch())
                .semester(request.getSemester())
                .credits(request.getCredits())
                .build();

        Subject savedSubject = subjectRepository.save(subject);

        return SubjectResponse.builder()
                .id(savedSubject.getId())
                .subjectCode(savedSubject.getSubjectCode())
                .subjectName(savedSubject.getSubjectName())
                .semester(savedSubject.getSemester())
                .credits(savedSubject.getCredits())
                .build();
    }

    public List<SubjectResponse> getAllSubjects() {

        return subjectRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<SubjectResponse> getSubjectsByBranch(String branch) {

        return subjectRepository.findByBranchOrBranch(
                        branch, "Common engineering")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private SubjectResponse mapToResponse(Subject subject) {
        return SubjectResponse.builder()
                .id(subject.getId())
                .subjectCode(subject.getSubjectCode())
                .subjectName(subject.getSubjectName())
                .semester(subject.getSemester())
                .credits(subject.getCredits())
                .build();
    }
}
