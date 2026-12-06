package com.nexatech.bodogami.strategy;

import com.nexatech.bodogami.entity.Multa;

import java.math.BigDecimal;
import java.util.List;

public interface QuitacaoStrategy {


    String getModalidade();


    List<BigDecimal> distribuir(List<Multa> multas, BigDecimal totalDevido, BigDecimal valorRecebido);
}