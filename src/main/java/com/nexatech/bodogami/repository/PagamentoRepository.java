package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.Pagamento;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PagamentoRepository extends JpaRepository<Pagamento, Integer> {

    List<Pagamento> findByPedidoId(Integer pedidoId);

    boolean existsByPedidoIdAndStatus(Integer pedidoId, StatusPagamento status);

    @Query("""
        SELECT p
        FROM Pagamento p
        LEFT JOIN p.pedido pedido
        LEFT JOIN p.aluguel aluguel
        WHERE p.idCliente = :idCliente
           OR pedido.cliente.id = :idCliente
           OR aluguel.cliente.id = :idCliente
        ORDER BY p.data DESC, p.id DESC
    """)
    List<Pagamento> buscarHistoricoPorCliente(@Param("idCliente") Integer idCliente);
}
