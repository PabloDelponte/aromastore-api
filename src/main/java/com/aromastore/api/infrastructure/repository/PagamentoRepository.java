
package com.aromastore.api.infrastructure.repository;

import com.aromastore.api.domain.model.Pagamento;
import com.aromastore.api.domain.model.StatusPagamento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagamentoRepository
        extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByPedidoId(Long pedidoId);

    boolean existsByPedidoIdAndStatus(
            Long pedidoId,
            StatusPagamento status);
}
