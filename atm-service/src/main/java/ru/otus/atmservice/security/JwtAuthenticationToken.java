package ru.otus.atmservice.security;

import java.util.Collection;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import ru.otus.security.AuthenticatedUser;

/**
 * Хранит JWT после Form Login. {@link #eraseCredentials()} не вызывается Spring Security
 * для очистки токена — он нужен для вызовов routing-service.
 */
public class JwtAuthenticationToken extends UsernamePasswordAuthenticationToken {

    public JwtAuthenticationToken(
            AuthenticatedUser principal, String accessToken, Collection<? extends GrantedAuthority> authorities) {
        super(principal, accessToken, authorities);
    }

    @Override
    public void eraseCredentials() {
        // JWT нужен для RoutingClient на протяжении сессии
    }
}
