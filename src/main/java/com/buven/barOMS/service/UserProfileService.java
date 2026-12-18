package com.buven.barOMS.service;

import com.buven.barOMS.dto.CurrentUserContext;
import com.buven.barOMS.dto.UserProfileResponse;
import com.buven.barOMS.entity.UserProfile;
import com.buven.barOMS.mapper.OwnerNameMapper;
import com.buven.barOMS.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
public class UserProfileService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Africa/Lagos");

    private final UserProfileRepository userProfileRepository;
    private final CurrentUserService currentUserService;
    private final OwnerNameMapper ownerNameMapper;

    public UserProfileService(
            UserProfileRepository userProfileRepository,
            CurrentUserService currentUserService,
            OwnerNameMapper ownerNameMapper
    ) {
        this.userProfileRepository = userProfileRepository;
        this.currentUserService = currentUserService;
        this.ownerNameMapper = ownerNameMapper;
    }

    @Transactional
    public UserProfileResponse currentUser(String authorizationHeader) {
        CurrentUserContext currentUser = currentUserService.currentUser(authorizationHeader);
        UserProfile profile = userProfileRepository.findByOwnerId(currentUser.ownerId())
                .or(() -> currentUser.email() == null ? Optional.empty() : userProfileRepository.findByEmailIgnoreCase(currentUser.email()))
                .orElseGet(UserProfile::new);

        profile.setOwnerId(currentUser.ownerId());
        profile.setEmail(currentUser.email());
        profile.setDisplayName(currentUser.displayName());
        profile.setFirstName(currentUser.firstName());
        profile.setLastName(currentUser.lastName());
        profile.setAvatarUrl(currentUser.avatarUrl());
        profile.setGroup(currentUser.group());
        profile.setRoles(String.join(",", currentUser.roles()));
        profile.setLastSeenAt(OffsetDateTime.now(BUSINESS_ZONE));

        return toResponse(userProfileRepository.save(profile));
    }

    private UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.getId(),
                ownerNameMapper.ownerName(profile.getOwnerId()),
                profile.getEmail(),
                profile.getDisplayName(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getAvatarUrl(),
                profile.getGroup(),
                rolesFromEntity(profile.getRoles()),
                profile.getLastSeenAt(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }

    private List<String> rolesFromEntity(String roles) {
        if (roles == null || roles.isBlank()) {
            return List.of();
        }

        return List.of(roles.split(","))
                .stream()
                .map(String::trim)
                .filter(role -> !role.isBlank())
                .toList();
    }

}
