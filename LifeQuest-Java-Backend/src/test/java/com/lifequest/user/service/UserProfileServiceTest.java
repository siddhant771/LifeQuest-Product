package com.lifequest.user.service;

import com.lifequest.user.dto.ProfileUpdateRequest;
import com.lifequest.user.entity.UserProfile;
import com.lifequest.user.repository.UserProfileRepository;
import com.lifequest.user.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserProfileServiceTest {

    @Test
    void createProfileReturnsExistingProfileOnRetry() {
        UserProfileRepository profiles = mock(UserProfileRepository.class);
        UserRepository users = mock(UserRepository.class);
        UserProfileService service = new UserProfileService(profiles, users);

        UUID userId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        profile.setTimezone("Asia/Kolkata");
        profile.setCreatedAt(now);
        profile.setUpdatedAt(now);

        when(profiles.existsById(userId)).thenReturn(true);
        when(profiles.findById(userId)).thenReturn(Optional.of(profile));

        var response = service.createProfile(userId);

        org.junit.jupiter.api.Assertions.assertEquals(userId, response.userId());
        org.mockito.Mockito.verify(profiles, org.mockito.Mockito.never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void updatingProfileMarksOnboardingAsCompleted() {
        UserProfileRepository profiles = mock(UserProfileRepository.class);
        UserRepository users = mock(UserRepository.class);
        UserProfileService service = new UserProfileService(profiles, users);

        UUID userId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        profile.setTimezone("Asia/Kolkata");
        profile.setCreatedAt(now);
        profile.setUpdatedAt(now);

        when(profiles.findById(userId)).thenReturn(Optional.of(profile));
        when(profiles.save(profile)).thenReturn(profile);

        var response = service.updateProfile(
                userId,
                new ProfileUpdateRequest("Learning Java and building products.", null, "Asia/Kolkata")
        );

        assertTrue(response.onboardingCompleted());
        verify(profiles).save(profile);
    }
}
