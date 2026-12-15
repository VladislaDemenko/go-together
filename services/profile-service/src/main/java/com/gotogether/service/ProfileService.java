package com.gotogether.service;

import com.gotogether.dto.UpdateProfileRequest;
import com.gotogether.entity.StudentProfile;
import com.gotogether.exception.ProfileNotFoundException;
import com.gotogether.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final StudentProfileRepository repository;

    @Transactional
    public StudentProfile updateMyProfile(UUID userId, UpdateProfileRequest request) {
        StudentProfile profile = repository.findById(userId)
                .orElseGet(() -> StudentProfile.builder()
                        .id(userId)
                        .fullName("Student " + userId)
                        .rating(5.0)
                        .isVerified(false)
                        .build());

        profile.setUniversity(request.getUniversity());
        profile.setFaculty(request.getFaculty());
        return repository.save(profile);
    }

    public StudentProfile getProfile(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProfileNotFoundException(id.toString()));
    }
}