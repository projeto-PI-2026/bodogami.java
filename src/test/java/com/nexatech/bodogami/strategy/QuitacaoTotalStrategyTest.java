package com.nexatech.bodogami.strategy;

import com.nexatech.bodogami.entity.Multa;
import com.nexatech.bodogami.exception.NegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuitacaoTotalStrategyTest {

    private final QuitacaoTotalStrategy strategy = new QuitacaoTotalStrategy();

    @Test
    void deveDistribuirTodoOSaldoDasMultas() {
        List<BigDecimal> valores = strategy.distribuir(
                List.of(multa("10.00"), multa("20.00")),
                new BigDecimal("30.00"),
                new BigDecimal("30.00")
        );

        assertEquals(new BigDecimal("10.00"), valores.get(0));
        assertEquals(new BigDecimal("20.00"), valores.get(1));
    }

    @Test
    void naoDeveAceitarValorDiferenteDoSaldoTotal() {
        assertThrows(NegocioException.class, () -> strategy.distribuir(
                List.of(multa("10.00")),
                new BigDecimal("10.00"),
                new BigDecimal("9.00")
        ));
    }

    private Multa multa(String valor) {
        Multa multa = new Multa();
        multa.setValor(new BigDecimal(valor));
        return multa;
    }
}
