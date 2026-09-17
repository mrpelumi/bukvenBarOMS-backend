package com.buven.barOMS.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record UserProfileResponse(
        Long id,
        String ownerId,
        String email,
        String displayName,
        String firstName,
        String lastName,
        String avatarUrl,
        String group,
        List<String> roles,
        OffsetDateTime lastSeenAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
