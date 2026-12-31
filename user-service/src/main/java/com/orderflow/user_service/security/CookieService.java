package com.orderflow.user_service.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class CookieService {

    private final String cookieName;
    private final boolean secure;
    private final long maxAgeMinutes;

    public CookieService(@Value("${auth.cookie-name}") String cookieName,
                         @Value("${auth.cookie-secure}") boolean secure,
                         @Value("${jwt.expiration-minutes}") long maxAgeMinutes) {
        this.cookieName = cookieName;
        this.secure = secure;
        this.maxAgeMinutes = maxAgeMinutes;
    }

    public ResponseCookie create(String token) {
        return build(token, Duration.ofMinutes(maxAgeMinutes));
    }

    public ResponseCookie clear() {
        return build("", Duration.ZERO);
    }

    private ResponseCookie build(String value, Duration maxAge) {
        return ResponseCookie.from(cookieName, value)
                .httpOnly(true)        // JavaScript cannot read it
                .secure(secure)
                .sameSite("Lax")       // blocks most cross-site (CSRF) requests
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
