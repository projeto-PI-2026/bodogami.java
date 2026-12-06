package com.nexatech.bodogami.service.strategy.login;

import com.nexatech.bodogami.dto.LoginRequestDto;
import com.nexatech.bodogami.dto.LoginResponseDto;
import com.nexatech.bodogami.service.strategy.TipoConta;

public interface LoginStrategy {

    TipoConta tipoConta();

    LoginResponseDto autenticar(LoginRequestDto dto);
}
