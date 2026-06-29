package ru.otus.security.constants;

import java.util.Set;

public enum SecurityRole {

    USER,
    ADMIN;

    public static final String ROLES_CLAIM = "roles";

    public String authority() {
        return "ROLE_" + name();
    }

    public static boolean isAdmin(Set<String> roles) {
        return roles != null && roles.contains(ADMIN.name());
    }
}
