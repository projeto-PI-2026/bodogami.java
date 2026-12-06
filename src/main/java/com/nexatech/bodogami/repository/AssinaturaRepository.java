package com.nexatech.bodogami.repository;

import com.nexatech.bodogami.entity.Assinatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssinaturaRepository extends JpaRepository<Assinatura, Integer> {

    Optional<Assinatura> findFirstByCliente_IdAndStatusOrderByDataInicioDescIdDesc(
            Integer idCliente, String status
    );

    List<Assinatura> findByCliente_Id(Integer idCliente);
}
