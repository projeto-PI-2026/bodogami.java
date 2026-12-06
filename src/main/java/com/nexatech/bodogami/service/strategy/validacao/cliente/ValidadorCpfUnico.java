package com.nexatech.bodogami.service.strategy.validacao.cliente;

import com.nexatech.bodogami.dto.Cliente.ClienteRequestDto;
import com.nexatech.bodogami.repository.ClienteRepository;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@Order(3)
public class ValidadorCpfUnico implements ValidadorCadastroCliente {

    private final ClienteRepository clienteRepository;

    public ValidadorCpfUnico(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public void validar(ClienteRequestDto dto) {
        String cpf = dto.getCpf() == null
                ? null
                : dto.getCpf().replaceAll("\\D", "");

        if (clienteRepository.existsByCpf(cpf)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CPF já cadastrado"
            );
        }
    }
}
