package ru.otus.routing.security.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import ru.otus.security.AuthenticatedUser;
import ru.otus.security.jwt.JwtService;

@Component
public class BearerJwtAuthenticationHandler implements AuthenticationHandler {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public BearerJwtAuthenticationHandler(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean supports(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        return authorization != null && authorization.startsWith(BEARER_PREFIX);
    }

    @Override
    public Optional<Authentication> authenticate(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return Optional.empty();
        }
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw new BadCredentialsException("Empty bearer token");
        }
        try {
            AuthenticatedUser user = jwtService.validateAndParse(token);
            return Optional.of(new UsernamePasswordAuthenticationToken(
                    user, token, List.of(new SimpleGrantedAuthority("ROLE_USER"))));
        } catch (RuntimeException ex) {
            throw new BadCredentialsException("Invalid bearer token", ex);
        }
    }
}
