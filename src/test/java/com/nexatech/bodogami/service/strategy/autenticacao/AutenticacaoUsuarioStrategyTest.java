package com.nexatech.bodogami.service.strategy.autenticacao;

import com.nexatech.bodogami.config.GerenciadorTokenJwt;
import com.nexatech.bodogami.dto.LoginRequestDto;
import com.nexatech.bodogami.dto.LoginResultadoDto;
import com.nexatech.bodogami.entity.Usuario;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AutenticacaoUsuarioStrategyTest {

    private static final String EMAIL = "funcionario@email.com";
    private static final String SENHA = "senha123";
    private static final String SENHA_CRIPTOGRAFADA = "$2a$10$hash";

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @InjectMocks
    private AutenticacaoUsuarioStrategy estrategia;

    private LoginRequestDto loginRequest() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail(EMAIL);
        dto.setSenha(SENHA);
        return dto;
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("Funcionário");
        usuario.setEmail(EMAIL);
        usuario.setSenha(SENHA_CRIPTOGRAFADA);
        return usuario;
    }

    @Nested
    @DisplayName("Teste autenticar")
    class AutenticarTest {

        @Test
        @DisplayName("Deve retornar token e dados do usuário quando credenciais forem válidas")
        void deveRetornarTokenQuandoCredenciaisValidas() {
            // Given
            Mockito.when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuario()));
            Mockito.when(passwordEncoder.matches(SENHA, SENHA_CRIPTOGRAFADA)).thenReturn(true);
            Mockito.when(gerenciadorTokenJwt.gerarToken(1, EMAIL, "USUARIO")).thenReturn("token-jwt");

            // When
            LoginResultadoDto resultado = estrategia.autenticar(loginRequest());

            // Then
            Assertions.assertEquals("token-jwt", resultado.token());
            Assertions.assertEquals(1, resultado.resposta().getId());
            Assertions.assertEquals(EMAIL, resultado.resposta().getEmail());
            Assertions.assertEquals("USUARIO", resultado.resposta().getTipo());
            Assertions.assertEquals("token-jwt", resultado.resposta().getToken());
        }
    }
}
