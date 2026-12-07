package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.LoginRequestDto;
import com.nexatech.bodogami.dto.LoginResultadoDto;
import com.nexatech.bodogami.service.strategy.autenticacao.ContextoAutenticacao;
import com.nexatech.bodogami.service.strategy.autenticacao.PerfilAcesso;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private ContextoAutenticacao contextoAutenticacao;

    @InjectMocks
    private AuthService authService;

    private LoginRequestDto loginRequest() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("teste@email.com");
        dto.setSenha("senha123");
        return dto;
    }

    @Nested
    @DisplayName("Teste login do cliente")
    class LoginClienteTest {

        @Test
        @DisplayName("Deve autenticar utilizando o perfil CLIENTE")
        void deveAutenticarComPerfilCliente() {
            // Given
            LoginRequestDto dto = loginRequest();
            LoginResultadoDto esperado = new LoginResultadoDto("token-cliente", null);
            Mockito.when(contextoAutenticacao.autenticar(PerfilAcesso.CLIENTE, dto)).thenReturn(esperado);

            // When
            LoginResultadoDto resultado = authService.loginCliente(dto);

            // Then
            Assertions.assertSame(esperado, resultado);
            Mockito.verify(contextoAutenticacao).autenticar(PerfilAcesso.CLIENTE, dto);
        }
    }
}
