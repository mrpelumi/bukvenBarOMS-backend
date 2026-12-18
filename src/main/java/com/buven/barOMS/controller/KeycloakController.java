package com.buven.barOMS.controller;

import com.buven.barOMS.dto.KeycloakUserResponse;
import com.buven.barOMS.dto.CreateKeycloakUserRequest;
import com.buven.barOMS.service.KeycloakAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/keycloak")
public class KeycloakController {
    private final KeycloakAdminService keycloakAdminService;

    public KeycloakController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping("/users/{ownerId}")
    public KeycloakUserResponse getUser(@PathVariable String ownerId, @AuthenticationPrincipal Jwt jwt) {
        requireAdmin(jwt);
        return keycloakAdminService.getUserByOwnerId(ownerId);
    }

    @PostMapping("/users")
    public ResponseEntity<KeycloakUserResponse> createUser(
            @Valid @RequestBody CreateKeycloakUserRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        requireAdmin(jwt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(keycloakAdminService.createUser(request, jwt.getSubject()));
    }

    @GetMapping("/users")
    public List<KeycloakUserResponse> usersCreatedByAdmin(@AuthenticationPrincipal Jwt jwt) {
        requireAdmin(jwt);
        return keycloakAdminService.getUsersCreatedBy(jwt.getSubject());
    }

    @PutMapping("/users/{userId}/disable")
    public ResponseEntity<Void> disableUser(@PathVariable String userId, @AuthenticationPrincipal Jwt jwt) {
        requireAdmin(jwt);
        keycloakAdminService.setUserEnabled(userId, false);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{userId}/activate")
    public ResponseEntity<Void> activateUser(@PathVariable String userId, @AuthenticationPrincipal Jwt jwt) {
        requireAdmin(jwt);
        keycloakAdminService.setUserEnabled(userId, true);
        return ResponseEntity.noContent().build();
    }

    private void requireAdmin(Jwt jwt) {
        if (jwt == null || !keycloakAdminService.isAdmin(jwt.getSubject())) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only members of the Keycloak admin group can manage users.");
        }
    }
}
