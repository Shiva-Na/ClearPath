package com.clearpath.service;

import com.clearpath.dto.request.CreateStudentAcademicProfileRequest;
import com.clearpath.dto.response.StudentAcademicProfileResponse;
import com.clearpath.entity.StudentAcademicProfile;
import com.clearpath.entity.User;
import com.clearpath.exception.DuplicateProfileException;
import com.clearpath.repository.StudentAcademicProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentAcademicProfileService {

    private final StudentAcademicProfileRepository studentAcademicProfileRepository;

    public StudentAcademicProfileResponse createAcademicProfile(
            CreateStudentAcademicProfileRequest request) {

        User user = (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (studentAcademicProfileRepository.existsByUser(user)) {
            throw new DuplicateProfileException();
        }

        StudentAcademicProfile profile = StudentAcademicProfile.builder()
                .user(user)
                .branch(request.getBranch())
                .currentSemester(request.getCurrentSemester())
                .cgpa(request.getCgpa())
                .build();

        StudentAcademicProfile savedProfile =
                studentAcademicProfileRepository.save(profile);

        return StudentAcademicProfileResponse.builder()
                .id(savedProfile.getId())
                .branch(savedProfile.getBranch())
                .currentSemester(savedProfile.getCurrentSemester())
                .cgpa(savedProfile.getCgpa())
                .build();
    }

    public StudentAcademicProfileResponse getAcademicProfile() {

        User user = (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        StudentAcademicProfile profile =
                studentAcademicProfileRepository.findByUser(user)
                        .orElseThrow(
                                com.clearpath.exception.AcademicProfileNotFoundException::new
                        );

        return StudentAcademicProfileResponse.builder()
                .id(profile.getId())
                .branch(profile.getBranch())
                .currentSemester(profile.getCurrentSemester())
                .cgpa(profile.getCgpa())
                .build();
    }
}