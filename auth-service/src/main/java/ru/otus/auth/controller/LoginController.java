package ru.otus.auth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.otus.auth.constants.ViewNameConstants;
import ru.otus.auth.service.UserService;
import ru.otus.common.dto.RegisterRequest;

import static ru.otus.auth.constants.ModelAttributeConstants.ERROR;
import static ru.otus.auth.constants.WebPathConstants.LOGIN;
import static ru.otus.auth.constants.WebPathConstants.REDIRECT_LOGIN_REGISTERED;
import static ru.otus.auth.constants.WebPathConstants.REGISTER;

@Controller
public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping(LOGIN)
    public String loginPage(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute(ERROR, "Неверное имя пользователя или пароль");
        }
        return ViewNameConstants.LOGIN;
    }

    @GetMapping(REGISTER)
    public String registerPage() {
        return ViewNameConstants.REGISTER;
    }

    @PostMapping(REGISTER)
    public String register(@RequestParam String username, @RequestParam String password, Model model) {
        try {
            userService.register(RegisterRequest.builder()
                    .username(username)
                    .password(password)
                    .build());
            return REDIRECT_LOGIN_REGISTERED;
        } catch (Exception ex) {
            model.addAttribute(ERROR, ex.getMessage());
            return ViewNameConstants.REGISTER;
        }
    }
}
