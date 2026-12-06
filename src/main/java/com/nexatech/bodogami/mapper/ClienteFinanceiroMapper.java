package com.nexatech.bodogami.mapper;
import com.nexatech.bodogami.dto.PendenciaResponseDto;
import com.nexatech.bodogami.entity.Multa;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClienteFinanceiroMapper {

    public static PendenciaResponseDto toPendenciaDto(Multa multa, LocalDate hoje) {
        if (multa == null) return null;

        PendenciaResponseDto dto = new PendenciaResponseDto();
        dto.setIdMulta(multa.getId());
        dto.setTipo(multa.getTipo());
        dto.setDescricao(multa.getDescricao());
        dto.setValor(multa.getValor());
        dto.setDataVencimento(multa.getDataVencimento());
        dto.setStatus(multa.getStatus());
        dto.setVencida(multa.estaVencida(hoje));
        dto.setIdAluguel(multa.getIdAluguel());
        if (multa.getAluguel() != null && multa.getAluguel().getPedido() != null) {
            dto.setCodigoRetirada(multa.getAluguel().getPedido().getCodigo());
        } else {
            dto.setCodigoRetirada(multa.getCodigoRetirada());
        }
        return dto;
    }

    public static List<PendenciaResponseDto> toPendenciaDto(List<Multa> multas, LocalDate hoje) {
        List<PendenciaResponseDto> dtos = new ArrayList<>();
        for (Multa multa : multas) dtos.add(toPendenciaDto(multa, hoje));
        return dtos;
    }


}
