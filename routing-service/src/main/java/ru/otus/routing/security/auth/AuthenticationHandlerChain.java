package ru.otus.routing.security.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationHandlerChain {

    private final List<AuthenticationHandler> handlers;

    public AuthenticationHandlerChain(List<AuthenticationHandler> handlers) {
        this.handlers = handlers;
    }

    public Optional<Authentication> authenticate(HttpServletRequest request) {
        for (AuthenticationHandler handler : handlers) {
            if (handler.supports(request)) {
                return handler.authenticate(request);
            }
        }
        return Optional.empty();
    }
}
