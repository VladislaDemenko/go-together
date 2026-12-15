package сom.gotogether.service;

import com.gotogether.dto.UpdateProfileRequest;
import com.gotogether.entity.StudentProfile;
import com.gotogether.exception.ProfileNotFoundException;
import com.gotogether.repository.StudentProfileRepository;
import com.gotogether.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private StudentProfileRepository repository;

    @InjectMocks
    private ProfileService profileService;

    @Test
    void getProfile_returnsProfile() {
        UUID id = UUID.randomUUID();
        StudentProfile profile = StudentProfile.builder()
                .id(id)
                .fullName("Ivan")
                .rating(4.8)
                .isVerified(true)
                .build();

        when(repository.findById(id)).thenReturn(Optional.of(profile));

        StudentProfile result = profileService.getProfile(id);

        assertEquals(id, result.getId());
        assertEquals("Ivan", result.getFullName());
    }

    @Test
    void getProfile_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProfileNotFoundException.class, () -> profileService.getProfile(id));
    }

    @Test
    void updateMyProfile_createsProfileIfAbsent() {
        UUID id = UUID.randomUUID();
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setUniversity("MGTU");
        request.setFaculty("IU");

        when(repository.findById(id)).thenReturn(Optional.empty());
        when(repository.save(any(StudentProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentProfile result = profileService.updateMyProfile(id, request);

        assertEquals("MGTU", result.getUniversity());
        assertEquals("IU", result.getFaculty());
        verify(repository).save(any(StudentProfile.class));
    }
}