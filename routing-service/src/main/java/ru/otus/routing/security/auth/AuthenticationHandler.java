package ru.otus.routing.security.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.security.core.Authentication;

public interface AuthenticationHandler {

    boolean supports(HttpServletRequest request);

    Optional<Authentication> authenticate(HttpServletRequest request);
}
