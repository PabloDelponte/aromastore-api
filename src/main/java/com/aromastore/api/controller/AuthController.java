package com.aromastore.api.controller;

import com.aromastore.api.application.dto.CadastroRequest;
import com.aromastore.api.application.dto.LoginRequest;
import com.aromastore.api.application.dto.TokenResponse;
import com.aromastore.api.application.service.AuthService;
import com.aromastore.api.domain.model.Usuario;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario cadastrar(
            @Valid @RequestBody CadastroRequest request) {

        return authService.cadastrar(request);
    }

    @PostMapping("/login")
    public TokenResponse login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}