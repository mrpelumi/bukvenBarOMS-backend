package com.buven.barOMS.dto;

import java.util.List;
import java.time.Instant;

public record KeycloakUserResponse(
        String ownerId,
        String username,
        String name,
        String firstName,
        String lastName,
        String email,
        List<String> groups,
        boolean enabled,
        Instant createdAt
) {
}
