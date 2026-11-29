package com.aromastore.api.application.dto;

import jakarta.validation.constraints.*;

public record EstoqueRequest(

    @NotNull
    @Positive
    Long unidadeId,

    @NotNull
    @Positive
    Long produtoId,

    @NotNull
    @Min(0)
    Integer quantidade

) {
}