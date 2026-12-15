package com.gotogether.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "student_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfile {

    @Id
    private UUID id;

    private String fullName;
    private String university;
    private String faculty;
    private Double rating;
    private Boolean isVerified;
}