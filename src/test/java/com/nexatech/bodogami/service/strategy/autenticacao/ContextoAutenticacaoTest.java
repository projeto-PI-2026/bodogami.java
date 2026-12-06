package com.nexatech.bodogami.service.strategy.autenticacao;

import com.nexatech.bodogami.dto.LoginRequestDto;
import com.nexatech.bodogami.dto.LoginResultadoDto;
import com.nexatech.bodogami.exception.EstrategiaNaoEncontradaException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

class ContextoAutenticacaoTest {

    private final LoginRequestDto dto = new LoginRequestDto();

    @Test
    @DisplayName("Deve lançar exceção de estratégia quando o perfil for nulo")
    void deveLancarExcecaoQuandoPerfilNulo() {
        ContextoAutenticacao contexto = new ContextoAutenticacao(List.of(
                new AutenticacaoClienteStrategy(null, null, null)
        ));

        Assertions.assertThrows(
                EstrategiaNaoEncontradaException.class,
                () -> contexto.autenticar(null, dto)
        );
    }

    @Test
    @DisplayName("Deve utilizar a estratégia do perfil informado")
    void deveUtilizarEstrategiaDoPerfilInformado() {
        LoginResultadoDto esperado = new LoginResultadoDto(null, null);
        AutenticacaoStrategy estrategia = new AutenticacaoStrategy() {
            @Override
            public PerfilAcesso perfil() {
                return PerfilAcesso.CLIENTE;
            }

            @Override
            public LoginResultadoDto autenticar(LoginRequestDto dto) {
                return esperado;
            }
        };
        ContextoAutenticacao contexto = new ContextoAutenticacao(List.of(estrategia));

        LoginResultadoDto resultado = contexto.autenticar(PerfilAcesso.CLIENTE, dto);

        Assertions.assertSame(esperado, resultado);
    }
}
