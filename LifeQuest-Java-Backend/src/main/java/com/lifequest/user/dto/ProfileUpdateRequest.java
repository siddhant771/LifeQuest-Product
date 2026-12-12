package com.lifequest.user.dto;



import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(

        @Size(max = 500, message = "Bio cannot exceed 500 characters")
        String bio,

        @Size(max = 500, message = "Avatar URL cannot exceed 500 characters")
        String avatarUrl,

        @Size(max = 100, message = "Timezone cannot exceed 100 characters")
        String timezone

) {}