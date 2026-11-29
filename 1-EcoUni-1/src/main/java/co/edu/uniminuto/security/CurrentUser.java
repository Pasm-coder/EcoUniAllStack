package co.edu.uniminuto.security;

import co.edu.uniminuto.exception.UnauthorizedException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long id() {

        Authentication authentication =
            SecurityContextHolder.getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Long)) {

            throw new UnauthorizedException(
                "Usuario no autenticado"
            );
        }

        return (Long) authentication.getPrincipal();
    }
}