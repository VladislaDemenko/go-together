package com.gotogether.controller;

import com.gotogether.entity.StudentProfile;
import com.gotogether.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/internal/v1/profiles")
@RequiredArgsConstructor
public class InternalProfileController {

    private final ProfileService profileService;

    @GetMapping("/{id}")
    public ResponseEntity<StudentProfile> getProfileInternal(@PathVariable UUID id) {
        return ResponseEntity.ok(profileService.getProfile(id));
    }
}