package com.nexatech.bodogami.service.strategy.validacao.jogo;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.exception.JogoInvalidoException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class ValidadorJogadores implements ValidadorJogo {

    @Override
    public void validar(Jogo jogo) {
        if (jogo.getMinJogadores() > jogo.getMaxJogadores()) {
            throw new JogoInvalidoException(
                    "A quantidade mínima de jogadores não pode ser maior que a máxima"
            );
        }
    }
}
