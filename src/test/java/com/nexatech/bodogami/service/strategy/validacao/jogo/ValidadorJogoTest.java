package com.nexatech.bodogami.service.strategy.validacao.jogo;

import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.exception.JogoInvalidoException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

class ValidadorJogoTest {

    private final ValidadorJogadores validadorJogadores = new ValidadorJogadores();
    private final ValidadorNomeBusca validadorNomeBusca = new ValidadorNomeBusca();

    private Jogo jogoComJogadores(Integer min, Integer max) {
        Jogo jogo = new Jogo();
        jogo.setMinJogadores(min);
        jogo.setMaxJogadores(max);
        return jogo;
    }

    @Nested
    @DisplayName("Teste validador de jogadores")
    class ValidadorJogadoresTest {

        @Test
        @DisplayName("Deve lançar exceção quando mínimo for maior que o máximo")
        void deveLancarExcecaoQuandoMinimoMaiorQueMaximo() {
            Assertions.assertThrows(
                    JogoInvalidoException.class,
                    () -> validadorJogadores.validar(jogoComJogadores(5, 2))
            );
        }
    }

    @Nested
    @DisplayName("Teste validador de nome da busca")
    class ValidadorNomeBuscaTest {

        @Test
        @DisplayName("Deve lançar exceção quando nome for nulo")
        void deveLancarExcecaoQuandoNomeNulo() {
            Assertions.assertThrows(JogoInvalidoException.class, () -> validadorNomeBusca.validar(null));
        }
    }

    @Nested
    @DisplayName("Teste contexto de validação do jogo")
    class ContextoValidacaoJogoTest {

        @Test
        @DisplayName("Deve executar validadores de jogo e de busca separadamente")
        void deveExecutarValidadoresDeJogoEDeBusca() {
            // Given
            ValidadorJogo validadorJogo = Mockito.mock(ValidadorJogo.class);
            ValidadorBuscaJogo validadorBusca = Mockito.mock(ValidadorBuscaJogo.class);
            ContextoValidacaoJogo contexto = new ContextoValidacaoJogo(List.of(validadorJogo), List.of(validadorBusca));
            Jogo jogo = jogoComJogadores(2, 4);

            // When
            contexto.validarJogo(jogo);
            contexto.validarBusca("Catan");

            // Then
            Mockito.verify(validadorJogo).validar(jogo);
            Mockito.verify(validadorBusca).validar("Catan");
        }
    }
}
