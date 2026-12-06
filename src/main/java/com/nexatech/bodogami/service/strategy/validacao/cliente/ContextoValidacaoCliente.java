package com.nexatech.bodogami.service.strategy.validacao.cliente;

import com.nexatech.bodogami.dto.Cliente.ClienteRequestDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContextoValidacaoCliente {

    private final List<ValidadorCadastroCliente> validadores;

    public ContextoValidacaoCliente(List<ValidadorCadastroCliente> validadores) {
        this.validadores = List.copyOf(validadores);
    }

    public void validar(ClienteRequestDto dto) {
        validadores.forEach(validador -> validador.validar(dto));
    }
}
