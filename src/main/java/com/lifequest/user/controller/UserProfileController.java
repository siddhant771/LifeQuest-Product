
package com.lifequest.user.controller;

import com.lifequest.user.dto.ProfileResponse;
import com.lifequest.user.dto.ProfileUpdateRequest;
import com.lifequest.user.service.UserProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/me/profile")
public class UserProfileController {

    private final UserProfileService profileService;

    public UserProfileController(UserProfileService profileService) {
        this.profileService = profileService;
    }

    // Temporary testing approach.
    // Replace with authenticated user ID from JWT later.
    private UUID getTestUserId() {
        return UUID.fromString("REPLACE-WITH-REGISTERED-USER-UUID");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse createProfile() {
        return profileService.createProfile(getTestUserId());
    }

    @GetMapping
    public ProfileResponse getProfile() {
        return profileService.getProfile(getTestUserId());
    }

    @PutMapping
    public ProfileResponse updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request
    ) {
        return profileService.updateProfile(
                getTestUserId(),
                request
        );
    }
}
