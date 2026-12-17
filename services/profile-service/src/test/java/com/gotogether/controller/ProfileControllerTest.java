package com.gotogether.controller;

import com.gotogether.ProfileServiceApplication;
import com.gotogether.controller.ProfileController;
import com.gotogether.entity.StudentProfile;
import com.gotogether.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProfileController.class)
@ContextConfiguration(classes = ProfileServiceApplication.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfileService profileService;

    @Test
    void getProfile_returnsOk() throws Exception {
        UUID id = UUID.randomUUID();
        StudentProfile profile = StudentProfile.builder()
                .id(id)
                .fullName("Ivan")
                .university("MGTU")
                .rating(4.8)
                .isVerified(true)
                .build();

        when(profileService.getProfile(id)).thenReturn(profile);

        mockMvc.perform(get("/api/v1/profiles/" + id))
                .andExpect(status().isOk());
    }

    @Test
    void getProfile_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(profileService.getProfile(id))
                .thenThrow(new com.gotogether.exception.ProfileNotFoundException(id.toString()));

        mockMvc.perform(get("/api/v1/profiles/" + id))
                .andExpect(status().isNotFound());
    }
}