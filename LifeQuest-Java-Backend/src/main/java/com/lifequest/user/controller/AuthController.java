package com.lifequest.user.controller;

import com.lifequest.user.dto.AuthResponse;
import com.lifequest.user.dto.LoginRequest;
import com.lifequest.user.dto.RegisterRequest;
import com.lifequest.user.dto.RegisterResponse;
import com.lifequest.user.service.AuthService;
import com.lifequest.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}