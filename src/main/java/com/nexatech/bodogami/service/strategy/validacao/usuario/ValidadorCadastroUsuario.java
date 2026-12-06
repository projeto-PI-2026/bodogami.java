package com.nexatech.bodogami.service.strategy.validacao.usuario;

import com.nexatech.bodogami.dto.Usuario.UsuarioRequestDto;

public interface ValidadorCadastroUsuario {

    void validar(UsuarioRequestDto dto);
}
