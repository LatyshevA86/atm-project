package ru.otus.atmservice.security;

import java.util.Set;
import java.util.stream.Collectors;

import lombok.experimental.UtilityClass;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import ru.otus.security.AuthenticatedUser;
import ru.otus.security.constants.SecurityRole;

@UtilityClass
public final class SecurityUtils {

    public static boolean isAdmin(AuthenticatedUser user) {
        return SecurityRole.isAdmin(user.roles());
    }

    public static Set<SimpleGrantedAuthority> toAuthorities(Set<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return Set.of();
        }
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(SecurityRole.valueOf(role).authority()))
                .collect(Collectors.toSet());
    }
}
