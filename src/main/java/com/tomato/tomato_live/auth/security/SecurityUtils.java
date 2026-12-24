
package com.tomato.tomato_live.auth.security;

import java.util.UUID;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import com.tomato.tomato_live.auth.entity.Role;

public final class SecurityUtils {

    private SecurityUtils() {
    }


    public static AuthenticatedUser getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                        instanceof Jwt jwt)) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication is required"
            );
        }

        String subject = jwt.getSubject();

        String roleClaim =
                jwt.getClaimAsString("role");

        if (subject == null || roleClaim == null) {

            throw new BadCredentialsException(
                    "Invalid authentication token"
            );
        }

        try {

            UUID userId = UUID.fromString(subject);

            Role role = Role.valueOf(roleClaim);

            return new AuthenticatedUser(
                    userId,
                    role
            );

        } catch (IllegalArgumentException exception) {

            throw new BadCredentialsException(
                    "Invalid authentication token"
            );
        }
    }


    public static UUID getCurrentUserId() {

        return getCurrentUser().userId();
    }


    public static Role getCurrentRole() {

        return getCurrentUser().role();
    }


    public static boolean isAdmin() {

        return getCurrentUser().isAdmin();
    }
}
