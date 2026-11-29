
package com.aromastore.api.infrastructure.gateway;

import com.aromastore.api.domain.model.StatusPagamento;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GatewayPagamentoMock {

    public StatusPagamento processar(boolean simularAprovacao) {

        if (simularAprovacao) {
            return StatusPagamento.APROVADO;
        }

        return StatusPagamento.RECUSADO;
    }

    public String gerarCodigoTransacao() {

        return "MOCK-" + UUID.randomUUID();
    }
}
