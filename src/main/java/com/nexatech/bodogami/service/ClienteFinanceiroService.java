package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.AlugueisClienteResponseDto;
import com.nexatech.bodogami.dto.AluguelResponseDto;
import com.nexatech.bodogami.dto.HistoricoEventoDto;
import com.nexatech.bodogami.dto.InadimplenteResponseDto;
import com.nexatech.bodogami.dto.PendenciasResponseDto;
import com.nexatech.bodogami.dto.QuitacaoRequestDto;
import com.nexatech.bodogami.dto.QuitacaoResponseDto;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.Assinatura;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Multa;
import com.nexatech.bodogami.entity.Pagamento;
import com.nexatech.bodogami.entity.enums.FormaPagamento;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import com.nexatech.bodogami.exception.NegocioException;
import com.nexatech.bodogami.mapper.ClienteFinanceiroMapper;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.AssinaturaRepository;
import com.nexatech.bodogami.repository.ClienteFinanceiroRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.PagamentoRepository;
import com.nexatech.bodogami.repository.UsuarioRepository;
import com.nexatech.bodogami.strategy.QuitacaoStrategy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ClienteFinanceiroService {

    public static final String SITUACAO_INADIMPLENTE = "INADIMPLENTE";
    public static final String SITUACAO_EM_DIA = "EM_DIA";
    public static final String STATUS_MULTA_PENDENTE = "PENDENTE";
    public static final String TIPO_PAGAMENTO_MULTA = "MULTA";

    private final ClienteFinanceiroRepository multaRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AluguelRepository aluguelRepository;
    private final PagamentoRepository pagamentoRepository;
    private final AssinaturaRepository assinaturaRepository;
    private final List<QuitacaoStrategy> estrategias;

    public ClienteFinanceiroService(
            ClienteFinanceiroRepository multaRepository,
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository,
            AluguelRepository aluguelRepository,
            PagamentoRepository pagamentoRepository,
            AssinaturaRepository assinaturaRepository,
            List<QuitacaoStrategy> estrategias
    ) {
        this.multaRepository = multaRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.aluguelRepository = aluguelRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.assinaturaRepository = assinaturaRepository;
        this.estrategias = estrategias;
    }

    @Transactional(readOnly = true)
    public PendenciasResponseDto consultarPendencias(Integer idCliente) {
        Cliente cliente = validarCliente(idCliente);
        List<Multa> multas = multaRepository.listarMultasPendentes(idCliente);

        PendenciasResponseDto resposta = new PendenciasResponseDto();
        resposta.setIdCliente(idCliente);
        resposta.setNomeCliente(cliente.getNome());
        resposta.setSituacaoFinanceira(definirSituacao(multas));
        resposta.setQuantidadePendencias(multas.size());
        resposta.setValorTotalEmAberto(somarValor(multas));
        resposta.setPendencias(
                ClienteFinanceiroMapper.toPendenciaDto(multas, LocalDate.now())
        );
        return resposta;
    }

    @Transactional(readOnly = true)
    public AlugueisClienteResponseDto listarAlugueis(Integer idCliente) {
        validarCliente(idCliente);

        List<Aluguel> alugueis =
                aluguelRepository.findByCliente_IdOrderByDataRetiradaDescIdDesc(idCliente);

        List<AluguelResponseDto> alugueisDto = new ArrayList<>();
        int totalJogos = 0;

        for (Aluguel aluguel : alugueis) {
            AluguelResponseDto dto = converterAluguel(aluguel);
            alugueisDto.add(dto);
            totalJogos += dto.getQuantidadeJogos();
        }

        AlugueisClienteResponseDto resposta = new AlugueisClienteResponseDto();
        resposta.setIdCliente(idCliente);
        resposta.setQuantidadeAlugueis(alugueisDto.size());
        resposta.setQuantidadeJogos(totalJogos);
        resposta.setAlugueis(alugueisDto);
        return resposta;
    }

    @Transactional(readOnly = true)
    public List<InadimplenteResponseDto> listarInadimplentes() {
        List<Multa> multasPendentes = multaRepository.listarTodasMultasPendentes();

        Set<Integer> idsAlugueis = new HashSet<>();
        for (Multa multa : multasPendentes) {
            idsAlugueis.add(multa.getIdAluguel());
        }

        Map<Integer, Aluguel> alugueisPorId = new HashMap<>();
        for (Aluguel aluguel : aluguelRepository.findAllById(idsAlugueis)) {
            alugueisPorId.put(aluguel.getId(), aluguel);
        }

        Map<Integer, List<Multa>> multasPorCliente = new LinkedHashMap<>();
        for (Multa multa : multasPendentes) {
            Aluguel aluguel = alugueisPorId.get(multa.getIdAluguel());
            if (aluguel != null) {
                multasPorCliente
                        .computeIfAbsent(aluguel.getCliente().getId(), chave -> new ArrayList<>())
                        .add(multa);
            }
        }

        List<InadimplenteResponseDto> resposta = new ArrayList<>();

        for (Map.Entry<Integer, List<Multa>> entrada : multasPorCliente.entrySet()) {
            Cliente cliente = clienteRepository.findById(entrada.getKey()).orElse(null);
            if (cliente == null) {
                continue;
            }

            List<Multa> multasCliente = entrada.getValue();
            InadimplenteResponseDto dto = new InadimplenteResponseDto();
            dto.setId(cliente.getId());
            dto.setNome(cliente.getNome());
            dto.setCpf(cliente.getCpf());
            dto.setEmail(cliente.getEmail());
            dto.setTelefone(cliente.getTelefone());
            dto.setCidade(cliente.getCidade());
            dto.setBairro(cliente.getBairro());

            Assinatura assinatura = assinaturaRepository
                    .findFirstByCliente_IdAndStatusOrderByDataInicioDescIdDesc(
                            cliente.getId(), "ATIVA"
                    )
                    .orElse(null);

            if (assinatura != null && assinatura.getPlano() != null) {
                dto.setPlano(assinatura.getPlano().getNome());
            }

            dto.setQuantidadeAlugueis((int) aluguelRepository.countByCliente_Id(cliente.getId()));
            dto.setQuantidadePendencias(multasCliente.size());
            dto.setValorEmAberto(somarValor(multasCliente));
            dto.setSituacaoFinanceira(SITUACAO_INADIMPLENTE);
            resposta.add(dto);
        }

        resposta.sort(
                Comparator.comparing(InadimplenteResponseDto::getValorEmAberto).reversed()
                        .thenComparing(InadimplenteResponseDto::getNome,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
        );

        return resposta;
    }

    @Transactional(readOnly = true)
    public List<HistoricoEventoDto> consultarHistorico(Integer idCliente) {
        validarCliente(idCliente);

        List<HistoricoEventoDto> eventos = new ArrayList<>();

        List<Aluguel> alugueis =
                aluguelRepository.findByCliente_IdOrderByDataRetiradaDescIdDesc(idCliente);

        for (Aluguel aluguel : alugueis) {
            HistoricoEventoDto evento = new HistoricoEventoDto();
            evento.setTipoEvento("ALUGUEL");
            evento.setIdReferencia(aluguel.getId());
            evento.setDataEvento(aluguel.getPedido().getDataHora());
            evento.setDescricao("Aluguel " + aluguel.getPedido().getCodigo());
            evento.setValor(aluguel.getValorTotal());
            evento.setStatus(aluguel.getStatus().name());
            eventos.add(evento);
        }

        Set<Integer> idsAlugueis = new HashSet<>();
        for (Aluguel aluguel : alugueis) {
            idsAlugueis.add(aluguel.getId());
        }

        List<Multa> multas = idsAlugueis.isEmpty()
                ? List.of()
                : multaRepository.findByIdAluguelIn(new ArrayList<>(idsAlugueis));

        for (Multa multa : multas) {
            HistoricoEventoDto evento = new HistoricoEventoDto();
            evento.setTipoEvento("MULTA");
            evento.setIdReferencia(multa.getId());
            evento.setDataEvento(multa.getDataVencimento().atStartOfDay());
            evento.setDescricao("Multa " + multa.getTipo()
                    + " - vencimento " + multa.getDataVencimento());
            evento.setValor(multa.getValor());
            evento.setStatus(multa.getStatus());
            eventos.add(evento);
        }

        List<Pagamento> pagamentos = pagamentoRepository.buscarHistoricoPorCliente(idCliente);
        for (Pagamento pagamento : pagamentos) {
            HistoricoEventoDto evento = new HistoricoEventoDto();
            evento.setTipoEvento("PAGAMENTO");
            evento.setIdReferencia(pagamento.getId());
            evento.setDataEvento(
                    pagamento.getDataPagamento() == null
                            ? pagamento.getData()
                            : pagamento.getDataPagamento()
            );

            String tipo = pagamento.getTipo() == null ? "PEDIDO" : pagamento.getTipo();
            String forma = pagamento.getFormaPagamento() == null
                    ? pagamento.getForma().name()
                    : pagamento.getFormaPagamento();
            String comprovante = pagamento.getNumeroComprovante() == null
                    ? "não informado"
                    : pagamento.getNumeroComprovante();

            evento.setDescricao("Pagamento " + tipo + " via " + forma
                    + " - comprovante " + comprovante);
            evento.setValor(pagamento.getValor());
            evento.setStatus(pagamento.getStatus().name());
            eventos.add(evento);
        }

        List<Assinatura> assinaturas = assinaturaRepository.findByCliente_Id(idCliente);
        for (Assinatura assinatura : assinaturas) {
            HistoricoEventoDto evento = new HistoricoEventoDto();
            evento.setTipoEvento("ASSINATURA");
            evento.setIdReferencia(assinatura.getId());
            evento.setDataEvento(assinatura.getDataInicio().atStartOfDay());
            evento.setDescricao("Plano " + assinatura.getPlano().getNome());
            evento.setValor(assinatura.getPlano().getValorMensal());
            evento.setStatus(assinatura.getStatus());
            eventos.add(evento);
        }

        eventos.sort(
                Comparator.comparing(HistoricoEventoDto::getDataEvento,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(HistoricoEventoDto::getTipoEvento,
                                Comparator.nullsLast(String::compareTo))
                        .thenComparing(HistoricoEventoDto::getIdReferencia,
                                Comparator.nullsLast(Comparator.reverseOrder()))
        );

        return eventos;
    }

    @Transactional(readOnly = true)
    public boolean clienteInadimplente(Integer idCliente) {
        validarCliente(idCliente);
        return !multaRepository.listarMultasPendentes(idCliente).isEmpty();
    }

    @Transactional
    public QuitacaoResponseDto quitarPendencia(
            Integer idCliente,
            Integer idUsuario,
            QuitacaoRequestDto dto
    ) {
        validarCliente(idCliente);

        if (idUsuario == null || !usuarioRepository.existsByIdAndAtivoTrue(idUsuario)) {
            throw new NegocioException(401, "Funcionário autenticado inexistente ou inativo");
        }

        validarIdsSemDuplicidade(dto.getIdsMultas());

        List<Multa> multas = multaRepository.buscarMultasParaQuitacao(
                dto.getIdsMultas(), idCliente
        );
        validarMultas(dto.getIdsMultas(), multas);

        BigDecimal totalDevido = somarValor(multas);
        QuitacaoStrategy estrategia = buscarEstrategia(dto.getModalidade());
        List<BigDecimal> valoresAplicados =
                estrategia.distribuir(multas, totalDevido, dto.getValor());

        LocalDateTime agora = LocalDateTime.now();
        Pagamento pagamento = new Pagamento();
        pagamento.setIdCliente(idCliente);
        pagamento.setIdUsuario(idUsuario);
        pagamento.setNumeroComprovante(dto.getNumeroComprovante());
        pagamento.setTipo(TIPO_PAGAMENTO_MULTA);
        pagamento.setValor(dto.getValor());
        pagamento.setFormaPagamento(dto.getFormaPagamento());
        pagamento.setForma(FormaPagamento.valueOf(dto.getFormaPagamento()));
        pagamento.setStatus(StatusPagamento.PAGO);
        pagamento.setData(agora);
        pagamento.setDataPagamento(agora);

        try {
            pagamento = pagamentoRepository.saveAndFlush(pagamento);
        } catch (DataIntegrityViolationException e) {
            throw new NegocioException(409,
                    "O número de comprovante informado já foi utilizado");
        }

        int multasQuitadas = 0;

        for (int i = 0; i < multas.size(); i++) {
            Multa multa = multas.get(i);
            BigDecimal aplicado = valoresAplicados.get(i);

            if (aplicado.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal saldoAtual = multa.getSaldo().subtract(aplicado);
            if (saldoAtual.compareTo(BigDecimal.ZERO) < 0) {
                throw new NegocioException(409,
                        "O valor distribuído ultrapassou o saldo da multa");
            }

            multa.setValor(saldoAtual);
            multa.setIdPagamento(pagamento.getId());

            if (saldoAtual.compareTo(BigDecimal.ZERO) == 0) {
                multa.setStatus("PAGA");
                multasQuitadas++;
            } else {
                multa.setStatus(STATUS_MULTA_PENDENTE);
            }

            multaRepository.save(multa);
        }

        List<Multa> restantes = multaRepository.listarMultasPendentes(idCliente);

        QuitacaoResponseDto resposta = new QuitacaoResponseDto();
        resposta.setIdPagamento(pagamento.getId());
        resposta.setIdCliente(idCliente);
        resposta.setNumeroComprovante(dto.getNumeroComprovante());
        resposta.setFormaPagamento(dto.getFormaPagamento());
        resposta.setValorPago(dto.getValor());
        resposta.setDataPagamento(agora);
        resposta.setMultasQuitadas(multasQuitadas);
        resposta.setPendenciasRestantes(restantes.size());
        resposta.setValorEmAbertoRestante(somarValor(restantes));
        resposta.setSituacaoFinanceira(definirSituacao(restantes));
        return resposta;
    }

    private AluguelResponseDto converterAluguel(Aluguel aluguel) {
        AluguelResponseDto dto = new AluguelResponseDto();
        dto.setId(aluguel.getId());
        dto.setCodigoRetirada(aluguel.getPedido().getCodigo());
        dto.setFormaRetirada(aluguel.getPedido().getModalidade().name());
        dto.setStatus(aluguel.getStatus().name());
        dto.setRetiradaAgendada(aluguel.getPedido().getDataRetirada().atStartOfDay());
        dto.setDevolucaoAgendada(aluguel.getPedido().getDataDevolucao().atStartOfDay());
        dto.setDataRetirada(aluguel.getDataRetirada().atStartOfDay());
        dto.setDataPrevistaDevolucao(aluguel.getDataPrevista());
        if (aluguel.getDataDevolucao() != null) {
            dto.setDataDevolucao(aluguel.getDataDevolucao().atStartOfDay());
        }
        dto.setQuantidadeJogos(aluguel.getItens().size());
        dto.setValorTotal(aluguel.getValorTotal());
        return dto;
    }

    private QuitacaoStrategy buscarEstrategia(String modalidade) {
        return estrategias.stream()
                .filter(estrategia ->
                        estrategia.getModalidade().equalsIgnoreCase(modalidade))
                .findFirst()
                .orElseThrow(() ->
                        new NegocioException(400, "Modalidade de quitação inválida"));
    }

    private Cliente validarCliente(Integer idCliente) {
        if (idCliente == null || idCliente <= 0) {
            throw new NegocioException(400, "Identificador de cliente inválido");
        }

        return clienteRepository.findById(idCliente)
                .orElseThrow(() -> new NegocioException(404, "Cliente não encontrado"));
    }

    private void validarIdsSemDuplicidade(List<Integer> ids) {
        Set<Integer> vistos = new HashSet<>();

        for (Integer id : ids) {
            if (id == null || id <= 0 || !vistos.add(id)) {
                throw new NegocioException(400,
                        "A lista de multas contém identificadores inválidos ou repetidos");
            }
        }
    }

    private void validarMultas(List<Integer> ids, List<Multa> multas) {
        if (multas.size() != ids.size()) {
            throw new NegocioException(404, "Multa não encontrada para este cliente");
        }

        for (Multa multa : multas) {
            if (!STATUS_MULTA_PENDENTE.equals(multa.getStatus())) {
                throw new NegocioException(409,
                        "A multa " + multa.getId() + " não está pendente");
            }
        }
    }

    private BigDecimal somarValor(List<Multa> multas) {
        BigDecimal total = BigDecimal.ZERO;
        for (Multa multa : multas) {
            total = total.add(multa.getSaldo());
        }
        return total;
    }

    private String definirSituacao(List<Multa> multasPendentes) {
        return multasPendentes.isEmpty() ? SITUACAO_EM_DIA : SITUACAO_INADIMPLENTE;
    }
}
