package сom.gotogether.controller;

import com.gotogether.controller.ProfileController;
import com.gotogether.entity.StudentProfile;
import com.gotogether.repository.StudentProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentProfileRepository repository;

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

        when(repository.findById(id)).thenReturn(Optional.of(profile));

        mockMvc.perform(get("/api/v1/profiles/" + id))
                .andExpect(status().isOk());
    }

    @Test
    void getProfile_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/profiles/" + id))
                .andExpect(status().isNotFound());
    }
}