package ru.otus.auth.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.otus.common.dto.TokenRequest;
import ru.otus.common.dto.TokenResponse;
import ru.otus.common.dto.UserDto;
import ru.otus.security.AuthenticatedUser;
import ru.otus.security.jwt.JwtService;

@Service
public class TokenService {

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final JwtService jwtService;

    public TokenService(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            UserService userService,
            JwtService jwtService) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    public TokenResponse issueToken(TokenRequest request) {
        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(request.username());
        } catch (Exception ex) {
            throw new BadCredentialsException("Invalid credentials", ex);
        }
        if (!passwordEncoder.matches(request.password(), userDetails.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        UserDto user = userService.getUserByUsername(request.username());
        String accessToken = jwtService.generateToken(new AuthenticatedUser(user.id(), user.username()));
        return new TokenResponse(accessToken, jwtService.getAccessTokenTtlSeconds());
    }
}
