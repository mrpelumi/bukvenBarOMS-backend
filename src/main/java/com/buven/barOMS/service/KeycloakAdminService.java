package com.buven.barOMS.service;

import com.buven.barOMS.dto.KeycloakUserResponse;
import com.buven.barOMS.dto.CreateKeycloakUserRequest;
import jakarta.annotation.PreDestroy;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class KeycloakAdminService {
    private static final Logger LOGGER = LoggerFactory.getLogger(KeycloakAdminService.class);
    private static final Duration OWNER_NAME_CACHE_TTL = Duration.ofMinutes(5);
    private static final String DEFAULT_USER_PASSWORD = "12345678";
    private static final String ADMIN_ID_ATTRIBUTE = "adminId";

    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;
    private final String adminGroup;
    private final ConcurrentMap<String, CachedOwnerName> ownerNameCache = new ConcurrentHashMap<>();
    private volatile Keycloak keycloak;

    public KeycloakAdminService(
            @Value("${keycloak.admin.server-url:}") String serverUrl,
            @Value("${keycloak.admin.realm:}") String realm,
            @Value("${keycloak.admin.client-id:}") String clientId,
            @Value("${keycloak.admin.client-secret:}") String clientSecret,
            @Value("${keycloak.admin.group:admin}") String adminGroup
    ) {
        this.serverUrl = serverUrl;
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.adminGroup = adminGroup;
    }

    public boolean isAdmin(String userId) {
        if (userId == null || userId.isBlank()) return false;
        try {
            return keycloakClient().realm(realm).users().get(userId).groups().stream()
                    .anyMatch(group -> adminGroup.equals(group.getName())
                            || (group.getPath() != null && (group.getPath().equals("/" + adminGroup)
                            || group.getPath().endsWith("/" + adminGroup))));
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Unable to verify Keycloak admin group membership.", exception);
        }
    }

    public KeycloakUserResponse getUserByOwnerId(String ownerId) {
        if (ownerId == null || ownerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner ID is required.");
        }

        try {
            var userResource = keycloakClient().realm(realm).users().get(ownerId.trim());
            UserRepresentation user = userResource.toRepresentation();
            List<String> groups = userResource.groups().stream()
                    .map(this::groupName)
                    .toList();

            return new KeycloakUserResponse(
                    displayName(user),
                    user.getUsername(),
                    displayName(user),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail(),
                    groups,
                    Boolean.TRUE.equals(user.isEnabled()),
                    createdAt(user)
            );
        } catch (NotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Keycloak user not found.", exception);
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to retrieve user details from Keycloak.", exception);
        }
    }

    public KeycloakUserResponse createUser(CreateKeycloakUserRequest request, String adminId) {
        if (request == null || request.email() == null || request.email().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required.");
        }
        if (adminId == null || adminId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin identity is required.");
        }

        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.email().trim());
        user.setEmail(request.email().trim());
        user.setEnabled(true);
        user.setEmailVerified(false);
        user.setAttributes(Map.of(ADMIN_ID_ATTRIBUTE, List.of(adminId)));
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(DEFAULT_USER_PASSWORD);
        credential.setTemporary(true);
        user.setCredentials(List.of(credential));

        try (Response response = keycloakClient().realm(realm).users().create(user)) {
            if (response.getStatus() == 201) {
                String location = response.getHeaderString("Location");
                String userId = location == null ? null : location.substring(location.lastIndexOf('/') + 1);
                if (userId != null && !userId.isBlank()) return getUserByOwnerId(userId);
            }
            if (response.getStatus() == 409) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A user with this email already exists.");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak could not create the user.");
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to create user in Keycloak.", exception);
        }
    }

    public List<KeycloakUserResponse> getUsersCreatedBy(String adminId) {
        if (adminId == null || adminId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin identity is required.");
        }
        try {
            return keycloakClient().realm(realm).users()
                    .searchByAttributes(ADMIN_ID_ATTRIBUTE + "=" + adminId.trim())
                    .stream().map(this::toResponse).toList();
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to retrieve users created by this admin.", exception);
        }
    }

    public void setUserEnabled(String userId, boolean enabled) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User ID is required.");
        }
        try {
            var userResource = keycloakClient().realm(realm).users().get(userId.trim());
            UserRepresentation user = userResource.toRepresentation();
            user.setEnabled(enabled);
            userResource.update(user);
        } catch (NotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Keycloak user not found.", exception);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to update user status in Keycloak.", exception);
        }
    }

    private KeycloakUserResponse toResponse(UserRepresentation user) {
        List<String> groups = keycloakClient().realm(realm).users().get(user.getId()).groups().stream()
                .map(this::groupName).toList();
        return new KeycloakUserResponse(user.getId(), user.getUsername(), displayName(user), user.getFirstName(),
                user.getLastName(), user.getEmail(), groups, Boolean.TRUE.equals(user.isEnabled()), createdAt(user));
    }

    private Instant createdAt(UserRepresentation user) {
        return user.getCreatedTimestamp() == null ? null : Instant.ofEpochMilli(user.getCreatedTimestamp());
    }

    public String getOwnerNameById(String ownerId) {
        if (ownerId == null || ownerId.isBlank()) {
            return ownerId;
        }

        String normalizedOwnerId = ownerId.trim();
        CachedOwnerName cached = ownerNameCache.get(normalizedOwnerId);
        Instant now = Instant.now();
        if (cached != null && cached.expiresAt().isAfter(now)) {
            return cached.name();
        }

        String ownerName = resolveOwnerName(normalizedOwnerId);
        ownerNameCache.put(normalizedOwnerId, new CachedOwnerName(ownerName, now.plus(OWNER_NAME_CACHE_TTL)));
        return ownerName;
    }

    @PreDestroy
    public void close() {
        if (keycloak != null) {
            keycloak.close();
        }
    }

    private Keycloak keycloakClient() {
        if (isBlank(serverUrl) || isBlank(realm) || isBlank(clientId) || isBlank(clientSecret)) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Keycloak Admin Client is not configured. Set KEYCLOAK_SERVER_URL, KEYCLOAK_REALM, " +
                            "KEYCLOAK_ADMIN_CLIENT_ID, and KEYCLOAK_ADMIN_CLIENT_SECRET."
            );
        }

        if (keycloak == null) {
            synchronized (this) {
                if (keycloak == null) {
                    keycloak = KeycloakBuilder.builder()
                            .serverUrl(serverUrl)
                            .realm(realm)
                            .clientId(clientId)
                            .clientSecret(clientSecret)
                            .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                            .build();
                }
            }
        }
        return keycloak;
    }

    private String groupName(GroupRepresentation group) {
        return group.getPath() == null || group.getPath().isBlank()
                ? group.getName()
                : group.getPath();
    }

    private String displayName(UserRepresentation user) {
        String firstName = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String lastName = user.getLastName() == null ? "" : user.getLastName().trim();
        String name = (firstName + " " + lastName).trim();
        return name.isBlank() ? user.getUsername() : name;
    }

    private String resolveOwnerName(String ownerId) {
        try {
            UserRepresentation user = keycloakClient().realm(realm).users().get(ownerId).toRepresentation();
            return displayName(user);
        } catch (NotFoundException exception) {
            return ownerId;
        } catch (RuntimeException exception) {
            LOGGER.warn("Could not resolve Keycloak owner name for ownerId {}. Returning the ID.", ownerId, exception);
            return ownerId;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private record CachedOwnerName(String name, Instant expiresAt) {
    }
}
