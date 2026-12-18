package com.buven.barOMS.mapper;

import com.buven.barOMS.service.KeycloakAdminService;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

@Component
public class OwnerNameMapper {
    private final KeycloakAdminService keycloakAdminService;

    public OwnerNameMapper(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @Named("ownerName")
    public String ownerName(String ownerId) {
        return keycloakAdminService.getOwnerNameById(ownerId);
    }
}
