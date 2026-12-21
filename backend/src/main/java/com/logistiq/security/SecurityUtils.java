package com.logistiq.security;

import com.logistiq.exception.AppException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static AuthenticatedUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw AppException.unauthorized("Authentication required.");
        }
        return user;
    }

    public static UUID currentOrgId() {
        return currentUser().organisationId();
    }

    public static UUID currentUserId() {
        return currentUser().id();
    }

    public static void verifyOrganisationAccess(UUID resourceOrgId) {
        AuthenticatedUser user = currentUser();
        if (!user.isSuperAdmin() && !user.organisationId().equals(resourceOrgId)) {
            throw AppException.forbidden("Cross-organisation access is denied.");
        }
    }
}
