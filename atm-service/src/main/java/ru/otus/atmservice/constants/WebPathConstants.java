package ru.otus.atmservice.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class WebPathConstants {

    public static final String LOGIN = "/login";
    public static final String ROOT = "/";
    public static final String WITHDRAW = "/withdraw";
    public static final String DEPOSIT = "/deposit";
    public static final String CSS_ALL = "/css/**";
    public static final String REDIRECT_WITHDRAW = "redirect:/withdraw";
    public static final String REDIRECT_DEPOSIT = "redirect:/deposit";
    public static final String REDIRECT_ROOT = "redirect:/";
}
