package ru.otus.atmservice.security;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import ru.otus.atmservice.config.properties.ApplicationProperties;
import ru.otus.atmservice.config.properties.AuthServiceProperties;
import ru.otus.common.dto.TokenRequest;
import ru.otus.common.dto.TokenResponse;
import ru.otus.security.AuthenticatedUser;
import ru.otus.security.jwt.JwtService;

@Component
public class AuthServiceAuthenticationProvider implements AuthenticationProvider {

    private final RestClient authRestClient;
    private final JwtService jwtService;
    private final AuthServiceProperties authProperties;

    public AuthServiceAuthenticationProvider(
        RestClient authRestClient, JwtService jwtService, ApplicationProperties properties)
    {
        this.authRestClient = authRestClient;
        this.jwtService = jwtService;
        this.authProperties = properties.integration().auth();
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        try {
            TokenResponse tokenResponse = authRestClient
                    .post()
                    .uri(authProperties.tokenUrl())
                    .body(TokenRequest.builder()
                            .username(username)
                            .password(password)
                            .build())
                    .retrieve()
                    .body(TokenResponse.class);

            if (tokenResponse == null || tokenResponse.accessToken() == null) {
                throw new BadCredentialsException("Invalid credentials");
            }

            AuthenticatedUser user = jwtService.validateAndParse(tokenResponse.accessToken());
            return new JwtAuthenticationToken(
                    user, tokenResponse.accessToken(), SecurityUtils.toAuthorities(user.roles()));
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new BadCredentialsException("Invalid credentials", ex);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
