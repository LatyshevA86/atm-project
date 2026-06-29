package ru.otus.auth.api;

import java.security.Principal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.otus.auth.config.OpenApiConfig;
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

@Tag(name = "Аутентификация", description = "Выдача JWT, регистрация и профиль пользователя")
@RestController
@RequestMapping(AUTH_BASE)
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final TokenService tokenService;

    @Operation(summary = "Получить JWT-токен", description = "Аутентификация по логину и паролю")
    @PostMapping(TOKEN)
    public TokenResponse token(@RequestBody TokenRequest request) {
        return tokenService.issueToken(request);
    }

    @Operation(summary = "Текущий пользователь", description = "Возвращает профиль аутентифицированного пользователя")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @GetMapping(ME)
    public UserDto me(Principal principal) {
        return userService.getUserByUsername(principal.getName());
    }

    @Operation(summary = "Регистрация", description = "Создание нового пользователя")
    @PostMapping(REGISTER)
    public UserDto register(@RequestBody RegisterRequest request) {
        return userService.register(request);
    }
}
