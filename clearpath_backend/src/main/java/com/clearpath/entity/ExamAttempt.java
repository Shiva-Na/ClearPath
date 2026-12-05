package com.clearpath.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "exam_attempts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentAcademicProfile studentAcademicProfile;

    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false)
    private Integer attemptNumber;

    @Column(nullable = false)
    private Double internalMarks;

    @Column(nullable = false)
    private Double externalMarks;

    @Column(nullable = false)
    private Double totalMarks;

    @Column(nullable = false)
    private Boolean passed;
}