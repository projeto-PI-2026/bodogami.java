package com.nexatech.bodogami.service.strategy.login;

import com.nexatech.bodogami.dto.LoginRequestDto;
import com.nexatech.bodogami.dto.LoginResponseDto;
import com.nexatech.bodogami.exception.EstrategiaNaoEncontradaException;
import com.nexatech.bodogami.service.strategy.TipoConta;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

class LoginStrategyResolverTest {

    private final LoginStrategy estrategia = new LoginStrategy() {
        @Override
        public TipoConta tipoConta() {
            return TipoConta.CLIENTE;
        }

        @Override
        public LoginResponseDto autenticar(LoginRequestDto dto) {
            return null;
        }
    };

    private final LoginStrategyResolver resolver = new LoginStrategyResolver(List.of(estrategia));

    @Test
    @DisplayName("Deve lançar exceção de estratégia quando o tipo de conta for nulo")
    void deveLancarExcecaoQuandoTipoContaNulo() {
        Assertions.assertThrows(
                EstrategiaNaoEncontradaException.class,
                () -> resolver.resolver(null)
        );
    }

    @Test
    @DisplayName("Deve resolver a estratégia do tipo de conta informado")
    void deveResolverEstrategiaDoTipoContaInformado() {
        Assertions.assertSame(estrategia, resolver.resolver(TipoConta.CLIENTE));
    }
}
