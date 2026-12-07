package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.DashboardAlugueisDto;
import com.nexatech.bodogami.dto.DashboardAtrasosDto;
import com.nexatech.bodogami.dto.DashboardFaturamentoDto;
import com.nexatech.bodogami.dto.DashboardInadimplentesDto;
import com.nexatech.bodogami.dto.DashboardJogoPopularDto;
import com.nexatech.bodogami.dto.DashboardManutencaoDto;
import com.nexatech.bodogami.dto.DashboardResumoDto;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.ExemplarRepository;
import com.nexatech.bodogami.repository.ItemAluguelRepository;
import com.nexatech.bodogami.repository.PedidoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private AluguelRepository aluguelRepository;

    @Mock
    private ItemAluguelRepository itemAluguelRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ExemplarRepository exemplarRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Nested
    @DisplayName("Teste buscar resumo")
    class BuscarResumoTest {

        @Test
        @DisplayName("Deve montar resumo com faturamento, aluguéis ativos, atrasos e inadimplentes")
        void deveMontarResumo() {
            // Given
            Mockito.when(aluguelRepository.somarFaturamento()).thenReturn(new BigDecimal("1500.00"));
            Mockito.when(aluguelRepository.countByStatus(StatusAluguel.ATIVO)).thenReturn(8L);
            Mockito.when(aluguelRepository.countByStatus(StatusAluguel.ATRASADO)).thenReturn(3L);
            Mockito.when(aluguelRepository.contarClientesDistintosPorStatus(StatusAluguel.ATRASADO)).thenReturn(2L);

            // When
            DashboardResumoDto resultado = dashboardService.buscarResumo();

            // Then
            Assertions.assertEquals(new BigDecimal("1500.00"), resultado.getFaturamento());
            Assertions.assertEquals(8L, resultado.getAlugueisAtivos());
            Assertions.assertEquals(3L, resultado.getAtrasos());
            Assertions.assertEquals(2L, resultado.getInadimplentes());
        }
    }

    @Nested
    @DisplayName("Teste indicadores individuais")
    class IndicadoresTest {

        @Test
        @DisplayName("Deve retornar faturamento dos pedidos pagos")
        void deveRetornarFaturamentoDosPedidosPagos() {
            Mockito.when(pedidoRepository.somarFaturamentoPorStatus(StatusPedido.PAGO)).thenReturn(new BigDecimal("900.00"));

            DashboardFaturamentoDto resultado = dashboardService.buscarFaturamento();

            Assertions.assertEquals(new BigDecimal("900.00"), resultado.getFaturamento());
        }

        @Test
        @DisplayName("Deve retornar total de aluguéis ativos")
        void deveRetornarTotalDeAlugueisAtivos() {
            Mockito.when(aluguelRepository.countByStatus(StatusAluguel.ATIVO)).thenReturn(5L);

            DashboardAlugueisDto resultado = dashboardService.buscarAlugueisAtivos();

            Assertions.assertEquals(5L, resultado.getTotalAlugueisAtivos());
        }
    }

    @Nested
    @DisplayName("Teste listagens")
    class ListagensTest {

        @Test
        @DisplayName("Deve buscar os 5 jogos mais alugados")
        void deveBuscarCincoJogosMaisAlugados() {
            // Given
            List<DashboardJogoPopularDto> esperado = List.of(new DashboardJogoPopularDto(1, "Catan", 10L));
            Mockito.when(itemAluguelRepository.buscarJogosMaisAlugados(PageRequest.of(0, 5))).thenReturn(esperado);

            // When
            List<DashboardJogoPopularDto> resultado = dashboardService.buscarJogosPopulares();

            // Then
            Assertions.assertSame(esperado, resultado);
        }
    }
}
