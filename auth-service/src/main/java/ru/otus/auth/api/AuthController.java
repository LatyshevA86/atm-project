package ru.otus.auth.api;

import java.security.Principal;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.otus.auth.service.TokenService;
import ru.otus.auth.service.UserService;
import ru.otus.common.dto.RegisterRequest;
import ru.otus.common.dto.TokenRequest;
import ru.otus.common.dto.TokenResponse;
import ru.otus.common.dto.UserDto;

import static ru.otus.auth.constants.ApiPathConstants.AUTH_BASE;
import static ru.otus.auth.constants.ApiPathConstants.ME;
import static ru.otus.auth.constants.ApiPathConstants.REGISTER;
import static ru.otus.auth.constants.ApiPathConstants.TOKEN;

@RestController
@RequestMapping(AUTH_BASE)
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final TokenService tokenService;

    @PostMapping(TOKEN)
    public TokenResponse token(@RequestBody TokenRequest request) {
        return tokenService.issueToken(request);
    }

    @GetMapping(ME)
    public UserDto me(Principal principal) {
        return userService.getUserByUsername(principal.getName());
    }

    @PostMapping(REGISTER)
    public UserDto register(@RequestBody RegisterRequest request) {
        return userService.register(request);
    }
}
