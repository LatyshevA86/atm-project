package ru.otus.auth.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class WebPathConstants {

    public static final String LOGIN = "/login";
    public static final String REGISTER = "/register";
    public static final String CSS_ALL = "/css/**";
    public static final String API_ALL = "/api/**";
    public static final String REDIRECT_LOGIN_REGISTERED = "redirect:/login?registered";
}
