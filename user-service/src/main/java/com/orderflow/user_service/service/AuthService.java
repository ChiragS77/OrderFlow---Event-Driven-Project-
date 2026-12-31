package com.orderflow.user_service.service;

import com.orderflow.user_service.dto.AuthResponse;
import com.orderflow.user_service.dto.LoginRequest;
import com.orderflow.user_service.dto.RegisterRequest;
import com.orderflow.user_service.dto.UserResponse;
import com.orderflow.user_service.entity.Role;
import com.orderflow.user_service.entity.User;
import com.orderflow.user_service.exception.EmailAlreadyExistsException;
import com.orderflow.user_service.exception.InvalidCredentialsException;
import com.orderflow.user_service.repository.UserRepository;
import com.orderflow.user_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Email already registered");
        }
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);          // everyone who registers is a CUSTOMER
        userRepository.save(user);
        return toResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        return toResponse(user);
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user), user.getId(),
                user.getName(), user.getEmail(), user.getRole().name());
    }

    public UserResponse getUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User no longer exists"));
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getRole().name());
    }

}
