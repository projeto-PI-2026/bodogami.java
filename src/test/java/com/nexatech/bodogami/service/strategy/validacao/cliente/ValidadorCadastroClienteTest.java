package com.nexatech.bodogami.service.strategy.validacao.cliente;

import com.nexatech.bodogami.dto.Cliente.ClienteRequestDto;
import com.nexatech.bodogami.repository.ClienteRepository;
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

import java.time.LocalDate;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ValidadorCadastroClienteTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ValidadorCpfUnico validadorCpfUnico;

    @InjectMocks
    private ValidadorEmailUnicoCliente validadorEmailUnico;

    private final ValidadorDataNascimento validadorDataNascimento = new ValidadorDataNascimento();
    private final ValidadorIdadeMinima validadorIdadeMinima = new ValidadorIdadeMinima();
    private final ValidadorTermoAceito validadorTermoAceito = new ValidadorTermoAceito();

    private ClienteRequestDto clienteRequest() {
        ClienteRequestDto dto = new ClienteRequestDto();
        dto.setCpf("123.456.789-00");
        dto.setEmail("cliente@email.com");
        dto.setDataNascimento(LocalDate.now().minusYears(25));
        dto.setAceitouTermo(true);
        return dto;
    }

    @Nested
    @DisplayName("Teste validador de CPF único")
    class ValidadorCpfUnicoTest {

        @Test
        @DisplayName("Deve lançar exceção quando CPF já estiver cadastrado")
        void deveLancarExcecaoQuandoCpfCadastrado() {
            Mockito.when(clienteRepository.existsByCpf("12345678900")).thenReturn(true);

            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> validadorCpfUnico.validar(clienteRequest())
            );

            Assertions.assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Teste validador de e-mail único")
    class ValidadorEmailUnicoClienteTest {

        @Test
        @DisplayName("Deve lançar exceção quando e-mail já estiver cadastrado")
        void deveLancarExcecaoQuandoEmailCadastrado() {
            Mockito.when(clienteRepository.existsByEmail("cliente@email.com")).thenReturn(true);

            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> validadorEmailUnico.validar(clienteRequest())
            );

            Assertions.assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Teste validador de data de nascimento")
    class ValidadorDataNascimentoTest {

        @Test
        @DisplayName("Deve lançar exceção quando data de nascimento for futura")
        void deveLancarExcecaoQuandoDataFutura() {
            ClienteRequestDto dto = clienteRequest();
            dto.setDataNascimento(LocalDate.now().plusDays(1));

            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> validadorDataNascimento.validar(dto)
            );

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, excecao.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Teste validador de idade mínima")
    class ValidadorIdadeMinimaTest {

        @Test
        @DisplayName("Deve lançar exceção quando cliente tiver menos de 18 anos")
        void deveLancarExcecaoQuandoMenorDeIdade() {
            ClienteRequestDto dto = clienteRequest();
            dto.setDataNascimento(LocalDate.now().minusYears(17));

            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> validadorIdadeMinima.validar(dto)
            );

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, excecao.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Teste validador de termo aceito")
    class ValidadorTermoAceitoTest {

        @Test
        @DisplayName("Deve lançar exceção quando termo não tiver sido aceito")
        void deveLancarExcecaoQuandoTermoNaoAceito() {
            ClienteRequestDto dto = clienteRequest();
            dto.setAceitouTermo(null);

            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> validadorTermoAceito.validar(dto)
            );

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, excecao.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Teste contexto de validação do cliente")
    class ContextoValidacaoClienteTest {

        @Test
        @DisplayName("Deve executar todos os validadores cadastrados")
        void deveExecutarTodosOsValidadores() {
            // Given
            ValidadorCadastroCliente primeiro = Mockito.mock(ValidadorCadastroCliente.class);
            ValidadorCadastroCliente segundo = Mockito.mock(ValidadorCadastroCliente.class);
            ContextoValidacaoCliente contexto = new ContextoValidacaoCliente(List.of(primeiro, segundo));
            ClienteRequestDto dto = clienteRequest();

            // When
            contexto.validar(dto);

            // Then
            Mockito.verify(primeiro).validar(dto);
            Mockito.verify(segundo).validar(dto);
        }
    }
}
