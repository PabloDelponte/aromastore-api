package com.aromastore.api.application.dto;

import com.aromastore.api.domain.model.CanalPedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record PedidoRequest(

    @NotNull(message = "A unidade é obrigatória.")
    @Positive(message = "O ID da unidade deve ser positivo.")
    Long unidadeId,

    @NotNull(message = "O canal do pedido é obrigatório.")
    CanalPedido canalPedido,

    @NotEmpty(message = "O pedido deve possuir pelo menos um item.")
    List<@NotNull @Valid ItemPedidoRequest> itens

) {}