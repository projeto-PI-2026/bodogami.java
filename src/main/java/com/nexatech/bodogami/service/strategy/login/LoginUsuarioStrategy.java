package com.nexatech.bodogami.service.strategy.login;

import com.nexatech.bodogami.config.GerenciadorTokenJwt;
import com.nexatech.bodogami.dto.LoginRequestDto;
import com.nexatech.bodogami.dto.LoginResponseDto;
import com.nexatech.bodogami.entity.Usuario;
import com.nexatech.bodogami.repository.UsuarioRepository;
import com.nexatech.bodogami.service.strategy.TipoConta;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class LoginUsuarioStrategy implements LoginStrategy {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final GerenciadorTokenJwt gerenciadorTokenJwt;

    public LoginUsuarioStrategy(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            GerenciadorTokenJwt gerenciadorTokenJwt
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.gerenciadorTokenJwt = gerenciadorTokenJwt;
    }

    @Override
    public TipoConta tipoConta() {
        return TipoConta.USUARIO;
    }

    @Override
    public LoginResponseDto autenticar(LoginRequestDto dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha inválidos"
                ));

        if (!passwordEncoder.matches(dto.getSenha(), usuario.getSenha())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos"
            );
        }

        String token = gerenciadorTokenJwt.gerarToken(
                usuario.getId(),
                usuario.getEmail(),
                "USUARIO"
        );

        LoginResponseDto resposta = new LoginResponseDto(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                "USUARIO"
        );
        resposta.setToken(token);

        return resposta;
    }
}
