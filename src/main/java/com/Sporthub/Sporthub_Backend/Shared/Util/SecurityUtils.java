package com.Sporthub.Sporthub_Backend.Shared.Util;

import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static String getEmailConnecte() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
