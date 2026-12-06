package com.nexatech.bodogami.service.strategy.validacao.cliente;

import com.nexatech.bodogami.dto.Cliente.ClienteRequestDto;

public interface ValidadorCadastroCliente {

    void validar(ClienteRequestDto dto);
}
