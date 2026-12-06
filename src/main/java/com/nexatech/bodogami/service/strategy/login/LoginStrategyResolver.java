package com.nexatech.bodogami.service.strategy.login;

import com.nexatech.bodogami.exception.EstrategiaNaoEncontradaException;
import com.nexatech.bodogami.service.strategy.TipoConta;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class LoginStrategyResolver {

    private final Map<TipoConta, LoginStrategy> estrategias;

    public LoginStrategyResolver(List<LoginStrategy> estrategias) {
        this.estrategias = estrategias.stream()
                .collect(Collectors.toUnmodifiableMap(
                        LoginStrategy::tipoConta,
                        Function.identity()
                ));
    }

    public LoginStrategy resolver(TipoConta tipoConta) {
        if (tipoConta == null) {
            throw new EstrategiaNaoEncontradaException(
                    "Tipo de conta não informado"
            );
        }

        LoginStrategy estrategia = estrategias.get(tipoConta);

        if (estrategia == null) {
            throw new EstrategiaNaoEncontradaException(
                    "Nenhuma estratégia de login cadastrada para " + tipoConta
            );
        }

        return estrategia;
    }
}
