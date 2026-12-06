package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.Multa;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClienteFinanceiroRepository extends JpaRepository<Multa, Integer> {

    @Query("""
        SELECT m
        FROM Multa m
        JOIN FETCH m.aluguel a
        JOIN FETCH a.pedido
        WHERE a.cliente.id = :idCliente
          AND m.status = 'PENDENTE'
        ORDER BY m.dataVencimento, m.id
    """)
    List<Multa> listarMultasPendentes(@Param("idCliente") Integer idCliente);

    @Query("""
        SELECT m
        FROM Multa m
        WHERE m.status = 'PENDENTE'
        ORDER BY m.dataVencimento, m.id
    """)
    List<Multa> listarTodasMultasPendentes();

    List<Multa> findByIdAluguelIn(List<Integer> idsAlugueis);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT m
        FROM Multa m
        WHERE m.id IN :ids
          AND m.idAluguel IN (
              SELECT a.id
              FROM Aluguel a
              WHERE a.cliente.id = :idCliente
          )
        ORDER BY m.dataVencimento, m.id
    """)
    List<Multa> buscarMultasParaQuitacao(
            @Param("ids") List<Integer> ids,
            @Param("idCliente") Integer idCliente
    );

}
