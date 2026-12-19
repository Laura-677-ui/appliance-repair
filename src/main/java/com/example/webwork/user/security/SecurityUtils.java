package com.example.webwork.user.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UserPrincipal currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return null;
        }
        return principal;
    }

    public static Long currentUserId() {
        UserPrincipal user = currentUser();
        return user == null ? null : user.getId();
    }

    public static String currentRealName() {
        UserPrincipal user = currentUser();
        return user == null ? "" : user.getRealName();
    }
}
