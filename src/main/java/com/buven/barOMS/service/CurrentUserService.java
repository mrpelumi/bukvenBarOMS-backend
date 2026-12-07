package com.buven.barOMS.service;

import com.buven.barOMS.dto.CurrentUserContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class CurrentUserService {
    private static final String BEARER_PREFIX = "Bearer ";

    private final ObjectMapper objectMapper;

    public CurrentUserService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public CurrentUserContext currentUser(String authorizationHeader) {
        JsonNode claims = claimsFromAuthorizationHeader(authorizationHeader);
        String ownerId = textClaim(claims, "sub");

        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT token is missing subject claim.");
        }

        validateExpiry(claims);

        String email = firstTextClaim(claims, "email", "preferred_username", "upn");

        return new CurrentUserContext(
                ownerId,
                email,
                displayName(claims, email),
                firstTextClaim(claims, "given_name", "first_name"),
                firstTextClaim(claims, "family_name", "last_name"),
                firstTextClaim(claims, "picture", "avatar_url"),
                firstGroupClaim(claims, "group", "groups"),
                roles(claims)
        );
    }

    private JsonNode claimsFromAuthorizationHeader(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authorization header must contain a Bearer token.");
        }

        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        System.out.println("Keycloak JWT token: " + token);
        String[] tokenParts = token.split("\\.");

        if (tokenParts.length < 2) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bearer token must be a JWT.");
        }

        try {
            byte[] decodedPayload = Base64.getUrlDecoder().decode(tokenParts[1]);
            return objectMapper.readTree(new String(decodedPayload, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT payload is not valid base64url.", exception);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT payload could not be read.", exception);
        }
    }

    private void validateExpiry(JsonNode claims) {
        JsonNode expiryClaim = claims.get("exp");

        if (expiryClaim == null || !expiryClaim.canConvertToLong()) {
            return;
        }

        Instant expiresAt = Instant.ofEpochSecond(expiryClaim.asLong());
        if (expiresAt.isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT token has expired.");
        }
    }

    private String displayName(JsonNode claims, String email) {
        String name = firstTextClaim(claims, "name", "display_name", "preferred_username");

        if (name != null) {
            return name;
        }

        if (email != null) {
            return email;
        }

        return "Current User";
    }

    private List<String> roles(JsonNode claims) {
        Set<String> roles = new LinkedHashSet<>();
        addRoleClaim(roles, claims.get("role"));
        addRoleClaim(roles, claims.get("roles"));
        addRoleClaim(roles, claims.get("authorities"));
        addRoleClaim(roles, claims.path("realm_access").get("roles"));
        addRoleClaim(roles, claims.path("resource_access").get("roles"));
        addRoleClaim(roles, claims.path("app_metadata").get("role"));
        addRoleClaim(roles, claims.path("app_metadata").get("roles"));

        return new ArrayList<>(roles);
    }

    private void addRoleClaim(Set<String> roles, JsonNode roleClaim) {
        if (roleClaim == null || roleClaim.isNull()) {
            return;
        }

        if (roleClaim.isArray()) {
            roleClaim.forEach(item -> addRole(roles, item.asText(null)));
            return;
        }

        String roleText = roleClaim.asText(null);
        if (roleText == null) {
            return;
        }

        for (String role : roleText.split(",")) {
            addRole(roles, role);
        }
    }

    private void addRole(Set<String> roles, String role) {
        if (role == null || role.isBlank()) {
            return;
        }

        roles.add(role.trim());
    }

    private String firstTextClaim(JsonNode claims, String... claimNames) {
        for (String claimName : claimNames) {
            String claim = textClaim(claims, claimName);
            if (claim != null) {
                return claim;
            }
        }

        return null;
    }

    private String textClaim(JsonNode claims, String claimName) {
        JsonNode claim = claims.get(claimName);

        if (claim == null || claim.isNull()) {
            return null;
        }

        String value = claim.asText(null);
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String groupClaim(JsonNode groupClaim) {
        if (groupClaim == null || groupClaim.isNull()) {
            return null;
        }

        if (groupClaim.isArray()) {
            List<String> groups = new ArrayList<>();
            groupClaim.forEach(group -> {
                String value = group.asText(null);
                if (value != null && !value.isBlank()) {
                    groups.add(value.trim());
                }
            });

            return groups.isEmpty() ? null : String.join(",", groups);
        }

        String value = groupClaim.asText(null);
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String firstGroupClaim(JsonNode claims, String... claimNames) {
        for (String claimName : claimNames) {
            String group = groupClaim(claims.get(claimName));
            if (group != null) {
                return group;
            }
        }

        return null;
    }
}
