package com.nexatech.bodogami.service.strategy.validacao.usuario;

import com.nexatech.bodogami.dto.Usuario.UsuarioRequestDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ContextoValidacaoUsuario {

    private final List<ValidadorCadastroUsuario> validadores;

    public ContextoValidacaoUsuario(List<ValidadorCadastroUsuario> validadores) {
        this.validadores = List.copyOf(validadores);
    }

    public void validar(UsuarioRequestDto dto) {
        validadores.forEach(validador -> validador.validar(dto));
    }
}
