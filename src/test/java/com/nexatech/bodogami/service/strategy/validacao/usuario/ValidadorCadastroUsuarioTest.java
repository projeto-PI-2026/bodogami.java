package com.nexatech.bodogami.service.strategy.validacao.usuario;

import com.nexatech.bodogami.dto.Usuario.UsuarioRequestDto;
import com.nexatech.bodogami.repository.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class ValidadorCadastroUsuarioTest {

    private static final String EMAIL = "funcionario@email.com";

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ValidadorEmailUnicoUsuario validadorEmailUnico;

    private UsuarioRequestDto usuarioRequest() {
        UsuarioRequestDto dto = new UsuarioRequestDto();
        dto.setEmail(EMAIL);
        return dto;
    }

    @Nested
    @DisplayName("Teste validador de e-mail único")
    class ValidadorEmailUnicoUsuarioTest {

        @Test
        @DisplayName("Deve lançar exceção quando e-mail já estiver cadastrado")
        void deveLancarExcecaoQuandoEmailCadastrado() {
            Mockito.when(usuarioRepository.existsByEmail(EMAIL)).thenReturn(true);

            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> validadorEmailUnico.validar(usuarioRequest())
            );

            Assertions.assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Teste contexto de validação do usuário")
    class ContextoValidacaoUsuarioTest {

        @Test
        @DisplayName("Deve executar todos os validadores cadastrados")
        void deveExecutarTodosOsValidadores() {
            // Given
            ValidadorCadastroUsuario validador = Mockito.mock(ValidadorCadastroUsuario.class);
            ContextoValidacaoUsuario contexto = new ContextoValidacaoUsuario(List.of(validador));
            UsuarioRequestDto dto = usuarioRequest();

            // When
            contexto.validar(dto);

            // Then
            Mockito.verify(validador).validar(dto);
        }
    }
}
