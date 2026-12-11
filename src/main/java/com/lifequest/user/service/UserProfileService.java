
package com.lifequest.user.service;

import com.lifequest.user.dto.ProfileResponse;
import com.lifequest.user.dto.ProfileUpdateRequest;
import com.lifequest.user.entity.User;
import com.lifequest.user.entity.UserProfile;
import com.lifequest.user.repository.UserProfileRepository;
import com.lifequest.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class UserProfileService {

    private final UserProfileRepository profileRepository;
    private final UserRepository userRepository;

    public UserProfileService(
            UserProfileRepository profileRepository,
            UserRepository userRepository
    ) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ProfileResponse createProfile(UUID userId) {

        if (profileRepository.existsById(userId)) {
            // Make onboarding retries safe if profile creation succeeded but the
            // following profile update was interrupted.
            UserProfile existing = profileRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Profile not found"));
            return toResponse(existing);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setBio(null);
        profile.setAvatarUrl(null);
        profile.setTimezone("Asia/Kolkata");
        profile.setOnboardingCompleted(false);

        OffsetDateTime now = OffsetDateTime.now();
        profile.setCreatedAt(now);
        profile.setUpdatedAt(now);

        UserProfile saved = profileRepository.save(profile);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {

        UserProfile profile = profileRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Profile not found"));

        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse updateProfile(
            UUID userId,
            ProfileUpdateRequest request
    ) {

        UserProfile profile = profileRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Profile not found"));

        if (request.bio() != null) {
            profile.setBio(request.bio());
        }

        if (request.avatarUrl() != null) {
            profile.setAvatarUrl(request.avatarUrl());
        }

        if (request.timezone() != null) {
            profile.setTimezone(request.timezone());
        }

        // Saving the onboarding profile marks the user's setup as complete.
        profile.setOnboardingCompleted(true);
        profile.setUpdatedAt(OffsetDateTime.now());

        UserProfile updated = profileRepository.save(profile);

        return toResponse(updated);
    }

    private ProfileResponse toResponse(UserProfile profile) {
        return new ProfileResponse(
                profile.getUserId(),
                profile.getBio(),
                profile.getAvatarUrl(),
                profile.getTimezone(),
                profile.isOnboardingCompleted(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}

