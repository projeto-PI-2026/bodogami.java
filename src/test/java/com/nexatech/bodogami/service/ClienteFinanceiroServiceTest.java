package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.AlugueisClienteResponseDto;
import com.nexatech.bodogami.dto.HistoricoEventoDto;
import com.nexatech.bodogami.dto.InadimplenteResponseDto;
import com.nexatech.bodogami.dto.PendenciasResponseDto;
import com.nexatech.bodogami.dto.QuitacaoRequestDto;
import com.nexatech.bodogami.dto.QuitacaoResponseDto;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.Assinatura;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.ItemAluguel;
import com.nexatech.bodogami.entity.Multa;
import com.nexatech.bodogami.entity.Pagamento;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.PlanoAssinatura;
import com.nexatech.bodogami.entity.enums.FormaPagamento;
import com.nexatech.bodogami.entity.enums.ModalidadePedido;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import com.nexatech.bodogami.exception.NegocioException;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.AssinaturaRepository;
import com.nexatech.bodogami.repository.ClienteFinanceiroRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.PagamentoRepository;
import com.nexatech.bodogami.repository.UsuarioRepository;
import com.nexatech.bodogami.strategy.QuitacaoStrategy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ClienteFinanceiroServiceTest {

    private static final Integer ID_CLIENTE = 1;
    private static final Integer ID_USUARIO = 10;

    @Mock
    private ClienteFinanceiroRepository multaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AluguelRepository aluguelRepository;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private AssinaturaRepository assinaturaRepository;

    @Mock
    private QuitacaoStrategy quitacaoStrategy;

    private ClienteFinanceiroService clienteFinanceiroService;

    @BeforeEach
    void setUp() {
        clienteFinanceiroService = new ClienteFinanceiroService(
                multaRepository,
                clienteRepository,
                usuarioRepository,
                aluguelRepository,
                pagamentoRepository,
                assinaturaRepository,
                List.of(quitacaoStrategy)
        );
    }

    private Cliente cliente(Integer id) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        cliente.setNome("Cliente " + id);
        cliente.setEmail("cliente" + id + "@email.com");
        return cliente;
    }

    private void mockarClienteExistente() {
        Mockito.when(clienteRepository.findById(ID_CLIENTE)).thenReturn(Optional.of(cliente(ID_CLIENTE)));
    }

    private Multa multa(Integer id, Integer idAluguel, String valor) {
        Multa multa = new Multa();
        multa.setId(id);
        multa.setIdAluguel(idAluguel);
        multa.setTipo("ATRASO");
        multa.setValor(new BigDecimal(valor));
        multa.setDataVencimento(LocalDate.now().minusDays(1));
        multa.setStatus(ClienteFinanceiroService.STATUS_MULTA_PENDENTE);
        return multa;
    }

    private Aluguel aluguel(Integer id, Cliente cliente) {
        Pedido pedido = new Pedido();
        pedido.setCodigo("PED-" + id);
        pedido.setModalidade(ModalidadePedido.PRESENCIAL);
        pedido.setDataHora(LocalDateTime.now().minusDays(5));
        pedido.setDataRetirada(LocalDate.now().minusDays(5));
        pedido.setDataDevolucao(LocalDate.now().minusDays(1));

        Aluguel aluguel = new Aluguel();
        aluguel.setId(id);
        aluguel.setCliente(cliente);
        aluguel.setPedido(pedido);
        aluguel.setStatus(StatusAluguel.DEVOLVIDO);
        aluguel.setDataRetirada(LocalDate.now().minusDays(5));
        aluguel.setDataPrevista(LocalDate.now().minusDays(1));
        aluguel.setDataDevolucao(LocalDate.now());
        aluguel.setValorTotal(new BigDecimal("50.00"));
        aluguel.setItens(List.of(new ItemAluguel(), new ItemAluguel()));
        return aluguel;
    }

    private QuitacaoRequestDto quitacaoRequest(List<Integer> idsMultas, String valor) {
        QuitacaoRequestDto dto = new QuitacaoRequestDto();
        dto.setIdsMultas(idsMultas);
        dto.setValor(new BigDecimal(valor));
        dto.setFormaPagamento("PIX");
        dto.setModalidade("TOTAL");
        dto.setNumeroComprovante("COMP-123");
        return dto;
    }

    @Nested
    @DisplayName("Teste consultar pendências")
    class ConsultarPendenciasTest {

        @Test
        @DisplayName("Deve retornar pendências e situação inadimplente quando houver multas")
        void deveRetornarPendenciasQuandoHouverMultas() {
            // Given
            mockarClienteExistente();
            Mockito.when(multaRepository.listarMultasPendentes(ID_CLIENTE))
                    .thenReturn(List.of(multa(1, 100, "10.00"), multa(2, 100, "15.50")));

            // When
            PendenciasResponseDto resultado = clienteFinanceiroService.consultarPendencias(ID_CLIENTE);

            // Then
            Assertions.assertEquals(ID_CLIENTE, resultado.getIdCliente());
            Assertions.assertEquals("Cliente 1", resultado.getNomeCliente());
            Assertions.assertEquals(ClienteFinanceiroService.SITUACAO_INADIMPLENTE, resultado.getSituacaoFinanceira());
            Assertions.assertEquals(2, resultado.getQuantidadePendencias());
            Assertions.assertEquals(new BigDecimal("25.50"), resultado.getValorTotalEmAberto());
            Assertions.assertEquals(2, resultado.getPendencias().size());
        }

        @Test
        @DisplayName("Deve lançar exceção quando id do cliente for inválido")
        void deveLancarExcecaoQuandoIdClienteInvalido() {
            NegocioException excecao = Assertions.assertThrows(
                    NegocioException.class,
                    () -> clienteFinanceiroService.consultarPendencias(0)
            );

            Assertions.assertEquals(400, excecao.getStatus());
            Mockito.verifyNoInteractions(clienteRepository, multaRepository);
        }
    }

    @Nested
    @DisplayName("Teste listar aluguéis")
    class ListarAlugueisTest {

        @Test
        @DisplayName("Deve listar aluguéis do cliente com a quantidade de jogos")
        void deveListarAlugueisDoCliente() {
            // Given
            mockarClienteExistente();
            Mockito.when(aluguelRepository.findByCliente_IdOrderByDataRetiradaDescIdDesc(ID_CLIENTE))
                    .thenReturn(List.of(aluguel(100, cliente(ID_CLIENTE)), aluguel(101, cliente(ID_CLIENTE))));

            // When
            AlugueisClienteResponseDto resultado = clienteFinanceiroService.listarAlugueis(ID_CLIENTE);

            // Then
            Assertions.assertEquals(ID_CLIENTE, resultado.getIdCliente());
            Assertions.assertEquals(2, resultado.getQuantidadeAlugueis());
            Assertions.assertEquals(4, resultado.getQuantidadeJogos());
            Assertions.assertEquals("PED-100", resultado.getAlugueis().get(0).getCodigoRetirada());
        }
    }

    @Nested
    @DisplayName("Teste listar inadimplentes")
    class ListarInadimplentesTest {

        @Test
        @DisplayName("Deve agrupar multas por cliente e ordenar pelo maior valor em aberto")
        void deveAgruparMultasPorClienteEOrdenarPorValor() {
            // Given
            Cliente clienteUm = cliente(1);
            Cliente clienteDois = cliente(2);
            Multa multaClienteUm = multa(1, 100, "10.00");
            Multa multaClienteDois = multa(2, 200, "30.00");
            Multa multaSemAluguel = multa(3, 999, "99.00");

            Mockito.when(multaRepository.listarTodasMultasPendentes())
                    .thenReturn(List.of(multaClienteUm, multaClienteDois, multaSemAluguel));
            Mockito.when(aluguelRepository.findAllById(ArgumentMatchers.anyIterable()))
                    .thenReturn(List.of(aluguel(100, clienteUm), aluguel(200, clienteDois)));
            Mockito.when(clienteRepository.findById(1)).thenReturn(Optional.of(clienteUm));
            Mockito.when(clienteRepository.findById(2)).thenReturn(Optional.of(clienteDois));

            PlanoAssinatura plano = new PlanoAssinatura();
            plano.setNome("Premium");
            Assinatura assinatura = new Assinatura();
            assinatura.setPlano(plano);
            Mockito.when(assinaturaRepository.findFirstByCliente_IdAndStatusOrderByDataInicioDescIdDesc(1, "ATIVA"))
                    .thenReturn(Optional.of(assinatura));
            Mockito.when(assinaturaRepository.findFirstByCliente_IdAndStatusOrderByDataInicioDescIdDesc(2, "ATIVA"))
                    .thenReturn(Optional.empty());
            Mockito.when(aluguelRepository.countByCliente_Id(ArgumentMatchers.anyInt())).thenReturn(3L);

            // When
            List<InadimplenteResponseDto> resultado = clienteFinanceiroService.listarInadimplentes();

            // Then
            Assertions.assertEquals(2, resultado.size());
            Assertions.assertEquals(2, resultado.get(0).getId());
            Assertions.assertEquals(new BigDecimal("30.00"), resultado.get(0).getValorEmAberto());
            Assertions.assertNull(resultado.get(0).getPlano());
            Assertions.assertEquals(1, resultado.get(1).getId());
            Assertions.assertEquals("Premium", resultado.get(1).getPlano());
            Assertions.assertEquals(3, resultado.get(1).getQuantidadeAlugueis());
            Assertions.assertEquals(ClienteFinanceiroService.SITUACAO_INADIMPLENTE, resultado.get(1).getSituacaoFinanceira());
        }
    }

    @Nested
    @DisplayName("Teste cliente inadimplente")
    class ClienteInadimplenteTest {

        @Test
        @DisplayName("Deve retornar verdadeiro quando houver multas pendentes")
        void deveRetornarVerdadeiroQuandoHouverMultas() {
            // Given
            mockarClienteExistente();
            Mockito.when(multaRepository.listarMultasPendentes(ID_CLIENTE)).thenReturn(List.of(multa(1, 100, "10.00")));

            // When / Then
            Assertions.assertTrue(clienteFinanceiroService.clienteInadimplente(ID_CLIENTE));
        }

        @Test
        @DisplayName("Deve retornar falso quando não houver multas pendentes")
        void deveRetornarFalsoQuandoNaoHouverMultas() {
            // Given
            mockarClienteExistente();
            Mockito.when(multaRepository.listarMultasPendentes(ID_CLIENTE)).thenReturn(List.of());

            // When / Then
            Assertions.assertFalse(clienteFinanceiroService.clienteInadimplente(ID_CLIENTE));
        }
    }

    @Nested
    @DisplayName("Teste quitar pendência")
    class QuitarPendenciaTest {

        private void mockarUsuarioAtivo() {
            Mockito.when(usuarioRepository.existsByIdAndAtivoTrue(ID_USUARIO)).thenReturn(true);
        }

        private Pagamento pagamentoSalvo() {
            Pagamento pagamento = new Pagamento();
            pagamento.setId(99);
            return pagamento;
        }

        @Test
        @DisplayName("Deve quitar todas as multas quando valor cobrir o total devido")
        void deveQuitarTodasAsMultas() {
            // Given
            mockarClienteExistente();
            mockarUsuarioAtivo();
            Multa multaUm = multa(1, 100, "10.00");
            Multa multaDois = multa(2, 100, "20.00");
            QuitacaoRequestDto dto = quitacaoRequest(List.of(1, 2), "30.00");

            Mockito.when(multaRepository.buscarMultasParaQuitacao(List.of(1, 2), ID_CLIENTE))
                    .thenReturn(List.of(multaUm, multaDois));
            Mockito.when(quitacaoStrategy.getModalidade()).thenReturn("TOTAL");
            Mockito.when(quitacaoStrategy.distribuir(ArgumentMatchers.anyList(), ArgumentMatchers.any(), ArgumentMatchers.any()))
                    .thenReturn(List.of(new BigDecimal("10.00"), new BigDecimal("20.00")));
            Mockito.when(pagamentoRepository.saveAndFlush(ArgumentMatchers.any(Pagamento.class))).thenReturn(pagamentoSalvo());
            Mockito.when(multaRepository.listarMultasPendentes(ID_CLIENTE)).thenReturn(List.of());

            // When
            QuitacaoResponseDto resultado = clienteFinanceiroService.quitarPendencia(ID_CLIENTE, ID_USUARIO, dto);

            // Then
            Assertions.assertEquals(99, resultado.getIdPagamento());
            Assertions.assertEquals(2, resultado.getMultasQuitadas());
            Assertions.assertEquals(0, resultado.getPendenciasRestantes());
            Assertions.assertEquals(ClienteFinanceiroService.SITUACAO_EM_DIA, resultado.getSituacaoFinanceira());
            Assertions.assertEquals("PAGA", multaUm.getStatus());
            Assertions.assertEquals(99, multaUm.getIdPagamento());
            Mockito.verify(multaRepository, Mockito.times(2)).save(ArgumentMatchers.any(Multa.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando funcionário estiver inativo")
        void deveLancarExcecaoQuandoFuncionarioInativo() {
            // Given
            mockarClienteExistente();
            Mockito.when(usuarioRepository.existsByIdAndAtivoTrue(ID_USUARIO)).thenReturn(false);

            // When / Then
            NegocioException excecao = Assertions.assertThrows(
                    NegocioException.class,
                    () -> clienteFinanceiroService.quitarPendencia(ID_CLIENTE, ID_USUARIO, quitacaoRequest(List.of(1), "10.00"))
            );

            Assertions.assertEquals(401, excecao.getStatus());
            Mockito.verifyNoInteractions(multaRepository, pagamentoRepository);
        }

        @Test
        @DisplayName("Deve lançar exceção quando lista de multas tiver ids repetidos")
        void deveLancarExcecaoQuandoIdsRepetidos() {
            // Given
            mockarClienteExistente();
            mockarUsuarioAtivo();

            // When / Then
            NegocioException excecao = Assertions.assertThrows(
                    NegocioException.class,
                    () -> clienteFinanceiroService.quitarPendencia(ID_CLIENTE, ID_USUARIO, quitacaoRequest(List.of(1, 1), "10.00"))
            );

            Assertions.assertEquals(400, excecao.getStatus());
        }

        @Test
        @DisplayName("Deve lançar exceção quando alguma multa não for encontrada")
        void deveLancarExcecaoQuandoMultaNaoEncontrada() {
            // Given
            mockarClienteExistente();
            mockarUsuarioAtivo();
            Mockito.when(multaRepository.buscarMultasParaQuitacao(List.of(1, 2), ID_CLIENTE))
                    .thenReturn(List.of(multa(1, 100, "10.00")));

            // When / Then
            NegocioException excecao = Assertions.assertThrows(
                    NegocioException.class,
                    () -> clienteFinanceiroService.quitarPendencia(ID_CLIENTE, ID_USUARIO, quitacaoRequest(List.of(1, 2), "10.00"))
            );

            Assertions.assertEquals(404, excecao.getStatus());
        }

        @Test
        @DisplayName("Deve lançar exceção quando multa não estiver pendente")
        void deveLancarExcecaoQuandoMultaNaoPendente() {
            // Given
            mockarClienteExistente();
            mockarUsuarioAtivo();
            Multa multaPaga = multa(1, 100, "10.00");
            multaPaga.setStatus("PAGA");
            Mockito.when(multaRepository.buscarMultasParaQuitacao(List.of(1), ID_CLIENTE)).thenReturn(List.of(multaPaga));

            // When / Then
            NegocioException excecao = Assertions.assertThrows(
                    NegocioException.class,
                    () -> clienteFinanceiroService.quitarPendencia(ID_CLIENTE, ID_USUARIO, quitacaoRequest(List.of(1), "10.00"))
            );

            Assertions.assertEquals(409, excecao.getStatus());
        }
    }
}
