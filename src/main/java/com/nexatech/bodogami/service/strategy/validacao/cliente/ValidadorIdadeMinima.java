package com.nexatech.bodogami.service.strategy.validacao.cliente;

import com.nexatech.bodogami.dto.Cliente.ClienteRequestDto;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Period;

@Component
@Order(2)
public class ValidadorIdadeMinima implements ValidadorCadastroCliente {

    @Override
    public void validar(ClienteRequestDto dto) {
        int idade = Period.between(
                dto.getDataNascimento(),
                LocalDate.now()
        ).getYears();

        if (idade < 18) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O cliente deve ter pelo menos 18 anos"
            );
        }
    }
}
