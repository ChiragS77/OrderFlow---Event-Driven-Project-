package com.orderflow.user_service.controller;

import com.orderflow.user_service.dto.AuthResponse;
import com.orderflow.user_service.dto.LoginRequest;
import com.orderflow.user_service.dto.RegisterRequest;
import com.orderflow.user_service.dto.UserResponse;
import com.orderflow.user_service.security.CookieService;
import com.orderflow.user_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CookieService cookieService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return respondWithCookie(HttpStatus.CREATED, authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return respondWithCookie(HttpStatus.OK, authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieService.clear().toString())
                .build();
    }

    // the gateway puts the verified user id in X-User-Id
    @GetMapping("/me")
    public UserResponse me(@RequestHeader("X-User-Id") Long userId) {
        return authService.getUser(userId);
    }

    private ResponseEntity<UserResponse> respondWithCookie(HttpStatus status, AuthResponse auth) {
        UserResponse body = new UserResponse(auth.getUserId(), auth.getName(),
                auth.getEmail(), auth.getRole());
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookieService.create(auth.getToken()).toString())
                .body(body);
    }
}
