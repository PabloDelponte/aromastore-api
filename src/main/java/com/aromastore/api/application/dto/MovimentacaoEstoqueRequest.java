package com.aromastore.api.application.dto;

import jakarta.validation.constraints.*;

public record MovimentacaoEstoqueRequest(

    @NotNull
    @Positive
    Integer quantidade

) {
}