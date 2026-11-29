
package com.aromastore.api.application.dto;

import com.aromastore.api.domain.model.FormaPagamento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PagamentoRequest(

    @NotNull(message = "O pedido é obrigatório.")
    @Positive(message = "O ID do pedido deve ser positivo.")
    Long pedidoId,

    @NotNull(message = "A forma de pagamento é obrigatória.")
    FormaPagamento formaPagamento,

    @NotNull(message = "O resultado da simulação é obrigatório.")
    Boolean simularAprovacao

) {}
