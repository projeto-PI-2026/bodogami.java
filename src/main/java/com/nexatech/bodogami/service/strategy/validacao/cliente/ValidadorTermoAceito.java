package com.nexatech.bodogami.service.strategy.validacao.cliente;

import com.nexatech.bodogami.dto.Cliente.ClienteRequestDto;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@Order(5)
public class ValidadorTermoAceito implements ValidadorCadastroCliente {

    @Override
    public void validar(ClienteRequestDto dto) {
        if (!Boolean.TRUE.equals(dto.getAceitouTermo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "É necessário aceitar o termo de locação"
            );
        }
    }
}
