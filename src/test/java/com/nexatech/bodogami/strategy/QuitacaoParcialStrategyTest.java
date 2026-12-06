package com.nexatech.bodogami.strategy;

import com.nexatech.bodogami.entity.Multa;
import com.nexatech.bodogami.exception.NegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuitacaoParcialStrategyTest {

    private final QuitacaoParcialStrategy strategy = new QuitacaoParcialStrategy();

    @Test
    void deveDistribuirPagamentoNaOrdemRecebida() {
        Multa primeira = multa("10.00");
        Multa segunda = multa("20.00");

        List<BigDecimal> valores = strategy.distribuir(
                List.of(primeira, segunda),
                new BigDecimal("30.00"),
                new BigDecimal("15.00")
        );

        assertEquals(new BigDecimal("10.00"), valores.get(0));
        assertEquals(new BigDecimal("5.00"), valores.get(1));
    }

    @Test
    void naoDeveAceitarValorIgualOuMaiorAoSaldoTotal() {
        assertThrows(NegocioException.class, () -> strategy.distribuir(
                List.of(multa("10.00")),
                new BigDecimal("10.00"),
                new BigDecimal("10.00")
        ));
    }

    private Multa multa(String valor) {
        Multa multa = new Multa();
        multa.setValor(new BigDecimal(valor));
        return multa;
    }
}
