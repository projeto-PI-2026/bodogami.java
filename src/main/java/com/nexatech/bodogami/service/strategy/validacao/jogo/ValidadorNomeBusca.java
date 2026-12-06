package com.nexatech.bodogami.service.strategy.validacao.jogo;

import com.nexatech.bodogami.exception.JogoInvalidoException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class ValidadorNomeBusca implements ValidadorBuscaJogo {

    @Override
    public void validar(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new JogoInvalidoException(
                    "Informe o nome do jogo para a busca"
            );
        }
    }
}
