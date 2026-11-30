package com.aromastore.api.application.dto;

public record TokenResponse(

    String token,
    String tipo,
    Long expiresIn,
    String nome,
    String email,
    String perfil

) {}