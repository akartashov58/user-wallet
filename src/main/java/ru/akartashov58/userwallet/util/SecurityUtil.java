package ru.akartashov58.userwallet.util;

import io.jsonwebtoken.JwtException;
import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@UtilityClass
public class SecurityUtil {

    public static Long getUserIdBySecurityContext() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new JwtException("No authentication found");
        }
        if (auth.getPrincipal() == null) {
            throw new JwtException("No principal found");
        }
        return (Long) auth.getPrincipal();
    }
}
