package com.example.matching.infrastructure.security;

import org.springframework.security.core.context.SecurityContextHolder;

public class CurrentUser {

    private CurrentUser() {}

    public static String email() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
