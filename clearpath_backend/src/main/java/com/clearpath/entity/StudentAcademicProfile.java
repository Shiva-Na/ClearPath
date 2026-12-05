package com.clearpath.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_academic_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentAcademicProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(nullable = false)
    private String branch;

    @Column(nullable = false)
    private Integer currentSemester;

    private Double cgpa;
}
