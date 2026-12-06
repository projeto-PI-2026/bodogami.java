package com.nexatech.bodogami.service.strategy.validacao.jogo;

import com.nexatech.bodogami.entity.Jogo;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContextoValidacaoJogo {

    private final List<ValidadorJogo> validadoresJogo;
    private final List<ValidadorBuscaJogo> validadoresBusca;

    public ContextoValidacaoJogo(
            List<ValidadorJogo> validadoresJogo,
            List<ValidadorBuscaJogo> validadoresBusca
    ) {
        this.validadoresJogo = List.copyOf(validadoresJogo);
        this.validadoresBusca = List.copyOf(validadoresBusca);
    }

    public void validarJogo(Jogo jogo) {
        validadoresJogo.forEach(validador -> validador.validar(jogo));
    }

    public void validarBusca(String nome) {
        validadoresBusca.forEach(validador -> validador.validar(nome));
    }
}
