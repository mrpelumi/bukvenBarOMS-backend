package com.buven.barOMS.dto;

import java.util.List;

public record CurrentUserContext(
        String ownerId,
        String email,
        String displayName,
        String firstName,
        String lastName,
        String avatarUrl,
        String group,
        List<String> roles
) {
}
