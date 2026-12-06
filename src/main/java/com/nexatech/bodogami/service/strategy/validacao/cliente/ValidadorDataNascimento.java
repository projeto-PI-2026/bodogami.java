package com.nexatech.bodogami.service.strategy.validacao.cliente;

import com.nexatech.bodogami.dto.Cliente.ClienteRequestDto;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Component
@Order(1)
public class ValidadorDataNascimento implements ValidadorCadastroCliente {

    @Override
    public void validar(ClienteRequestDto dto) {
        LocalDate hoje = LocalDate.now();
        LocalDate nascimento = dto.getDataNascimento();

        if (nascimento == null || nascimento.isAfter(hoje)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Data de nascimento inválida"
            );
        }
    }
}
