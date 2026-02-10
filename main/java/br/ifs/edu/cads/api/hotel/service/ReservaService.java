package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.*;
import br.ifs.edu.cads.api.hotel.entity.*;
import br.ifs.edu.cads.api.hotel.entity.acessories.ReservaConvidado;
import br.ifs.edu.cads.api.hotel.entity.acessories.ReservaQuarto;
import br.ifs.edu.cads.api.hotel.enumeration.FormaPagamento;
import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.report.*;
import br.ifs.edu.cads.api.hotel.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final HospedeRepository hospedeRepository;
    private final QuartoRepository quartoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ReservaQuartoRepository reservaQuartoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CidadeRepository cidadeRepository;
    private final EstadoRepository estadoRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ReservaService(ReservaRepository reservaRepository, HospedeRepository hospedeRepository,
                          QuartoRepository quartoRepository, FuncionarioRepository funcionarioRepository,
                          ReservaQuartoRepository reservaQuartoRepository, UsuarioRepository usuarioRepository,
                          CidadeRepository cidadeRepository, EstadoRepository estadoRepository,
                          CancelamentoRepository cancelamentoRepository) {

        this.reservaRepository = reservaRepository;
        this.hospedeRepository = hospedeRepository;
        this.quartoRepository = quartoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.reservaQuartoRepository = reservaQuartoRepository;
        this.usuarioRepository = usuarioRepository;
        this.cidadeRepository = cidadeRepository;
        this.estadoRepository = estadoRepository;

    }

    public ReservaDTO toDTO(Reserva reserva) {
        Long hospedeId = reserva.getHospede() != null ?
                reserva.getHospede().getHospedeId() : null;
        List<Long> quartosIds = reserva.getReservaQuarto()
                .stream()
                .map(rq -> rq.getQuarto().getId())
                .toList();
        Long funcionarioId = reserva.getFuncionario() != null ?
                reserva.getFuncionario().getFuncId() : null;
        List<Long> convidadosIds = reserva.getReservaConvidado() != null ?
                reserva.getReservaConvidado().stream().map(rc -> rc.getConvidado().getHospedeId()).toList() : null;

        return new ReservaDTO(reserva.getId(), quartosIds, hospedeId, funcionarioId, convidadosIds, reserva.getDataInicio(), reserva.getDataFim(), reserva.getPagamento());
    }

    public ReservaDTO buscarPorId(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada!"));

        return toDTO(reserva);
    }

    public List<ReservaDTO> buscarPorHospede(Long hospedeId) {
        if (!hospedeRepository.existsById(hospedeId)) {
            throw new RecursoNaoEncontradoException("Hospede inexistente!");
        }

        return reservaRepository.findByHospede(hospedeId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ReservaDTO> buscarPorDataInicio(LocalDate dataInicio) {

        return reservaRepository.findByDataInicio(dataInicio)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ReservaDTO> buscarPorQuarto(Long quartoId) {
        if (!quartoRepository.existsById(quartoId)) {
            throw new RecursoNaoEncontradoException("Quarto inexistente!");
        }

        return reservaQuartoRepository.findByQuartoId(quartoId)
                .stream()
                .map(ReservaQuarto::getReserva)
                .distinct()
                .map(this::toDTO)
                .toList();
    }

    public Reserva fromDTO(ReservaDTO reservaDTO) {
        Hospede hospede = hospedeRepository.findById(reservaDTO.hospedeId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Hospede não encontrado!"));

        Funcionario funcionario = null;

        if (reservaDTO.funcionarioId() != null) {
            funcionario = funcionarioRepository.findById(reservaDTO.funcionarioId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado!"));
        }

        Reserva reserva = new Reserva(reservaDTO.id(), reservaDTO.dataInicio(), reservaDTO.dataFim(), new ArrayList<>(), hospede, reservaDTO.pagamento());
        reserva.setFuncionario(funcionario);

        return reserva;
    }

    public List<ReservaDTO> listarTodas() {
        return reservaRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional
    public ReservaDTO cadastrarReserva(ReservaDTO reservaDTO) {
        if (reservaDTO.id() != null) {
            if (reservaRepository.existsById(reservaDTO.id())) {
                throw new RegraDeNegocioException("Reserva já existe!");
            }
        }

        Reserva reserva = fromDTO(reservaDTO);
        reserva.setReservaConvidado(null);
        BigDecimal diarias = BigDecimal.ZERO;
        boolean estado = true;
        Quarto q = null;

        if (reservaDTO.quartosIds() != null) {
            for (Long id : reservaDTO.quartosIds()) {
                while (estado) {
                    q = quartoRepository.findById(id)
                            .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto não encontrado!"));

                    if (reservaQuartoRepository
                            .existsByQuartoIdAndReservaDataInicioLessThanEqualAndReservaDataFimGreaterThanEqual(
                                    id,
                                    reservaDTO.dataInicio(),
                                    reservaDTO.dataFim()
                            )) {
                        throw new RegraDeNegocioException("Já existe reserva para o quarto " + id + " dentro do período estipulado!");
                    }

                    estado = false;
                }

                ReservaQuarto rq = new ReservaQuarto();
                rq.setQuarto(q);
                rq.setReserva(reserva);
                diarias = diarias.add(q.getCategoria().getValorDiaria());
                rq.setValorDiaria(q.getCategoria().getValorDiaria());
                reserva.getReservaQuarto().add(rq);
            }
        }

        reserva.setStatus(StatusReserva.RESERVADO);
        reserva.setDataReserva(LocalDate.now());
        reserva.setValorDiaria(diarias);
        reservaRepository.save(reserva);

        return toDTO(reserva);
    }

    @Transactional
    public ReservaDTO realizarCheckin(Long id, Long funcionarioId, List<HospedeDTO> hospedesDTO) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada!"));

        if (reserva.getStatus() != StatusReserva.RESERVADO) {
            throw new RegraDeNegocioException("Reserva só pode fazer Check-in se estiver Reservada!");
        }

        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado!"));

        List<Quarto> quartos = reserva.getReservaQuarto()
                .stream().map(ReservaQuarto::getQuarto).toList();

        int maxHospedes = quartos.stream().mapToInt(q -> q.getCategoria().getMax_hospedes()).sum();

        for (HospedeDTO hDTO : hospedesDTO) {
            if (hDTO.hospedeId() != null) {
                Hospede convidado = hospedeRepository.findById(hDTO.hospedeId())
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Hospede não encontrado!"));

                ReservaConvidado rc = new ReservaConvidado();
                rc.setReserva(reserva);
                rc.setConvidado(convidado);
                reserva.getReservaConvidado().add(rc);
            } else {
                Cidade c = cidadeRepository.findById(hDTO.cidadeId())
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Cidade não encontrada!"));
                Estado e = estadoRepository.findById(hDTO.sigla())
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Estado não encontrado!"));

                Hospede convidado = new Hospede();
                convidado.setNome(hDTO.nome());
                convidado.setCpf(hDTO.cpf());
                convidado.setDataNascimento(hDTO.dataNascimento());
                convidado.setTelefone(hDTO.telefone());
                convidado.setCidade(c);
                convidado.setEstado(e);
                hospedeRepository.save(convidado);

                ReservaConvidado rc = new ReservaConvidado();
                rc.setReserva(reserva);
                rc.setConvidado(convidado);
            }

            int totalHospedes = 1 + hospedesDTO.size() + 1;
            if (totalHospedes > maxHospedes) {
                throw new RegraDeNegocioException("Limite de hospedes excedido!");
            }
        }
        reserva.setStatus(StatusReserva.CHECKIN);
        reserva.setFuncionario(funcionario);
        LocalDateTime agora = LocalDateTime.now();
        reserva.setDataCheckin(agora);
        reservaRepository.save(reserva);
        return toDTO(reserva);
    }

    @Transactional
    public ReservaDTO realizarCheckout(Long id, Long funcionarioId) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada"));
        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado!"));

        if (reserva.getStatus() != StatusReserva.CHECKIN) {
            throw new RegraDeNegocioException("So pode ser realizado checkout de uma reserva em checkin!");
        }

        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime limiteCheckout = reserva.getDataFim().atTime(12, 0);

        boolean checkoutAtrasado = agora.isAfter(limiteCheckout);
        BigDecimal multa = BigDecimal.ZERO;
        long dias = ChronoUnit.DAYS.between(reserva.getDataInicio(), reserva.getDataFim());

        if (checkoutAtrasado) {
            for (ReservaQuarto rQ : reserva.getReservaQuarto()) {
                multa = multa.add(rQ.getValorDiaria().multiply(BigDecimal.valueOf(dias)));
            }
            reserva.setMulta(multa);
            reserva.setStatus(StatusReserva.CHECKOUT_COM_MULTA);
        } else {
            reserva.setMulta(BigDecimal.ZERO);
            reserva.setStatus(StatusReserva.CHECKOUT);
        }

        reserva.setDataCheckout(agora);
        reserva.setFuncionario(funcionario);
        reservaRepository.save(reserva);
        return toDTO(reserva);
    }

    @Transactional
    public void deletar(Long id) {
        if (!reservaRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Reserva não encontrada!");
        }

        reservaRepository.deleteById(id);
    }

    public List<RelatorioReservaDTO> gerarRelatorioReserva(String email, String senha, LocalDate dataInicio, LocalDate dataFim) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário inválido!"));
        PasswordEncoder enconder = new BCryptPasswordEncoder();

        if (!enconder.matches(senha, usuario.getSenha())) {
            throw new RegraDeNegocioException("Senha inválida!");
        }
        return switch (usuario.getPapel()) {
            case GERENTE, RECEPCIONISTA -> reservaRepository.gerarRelatorioReserva(dataInicio, dataFim);
            default -> throw new RegraDeNegocioException("Usuário não permitido!");
        };
    }

    public Page<RelatorioFormaPagamentoDTO> gerarRelatorioFormaPagamento(String email, String senha, FormaPagamento pagamento, LocalDate dataInicio, LocalDate dataFim, int page, int size) {
        Usuario usuario = autenticar(email, senha);

        if (usuario.getPapel() != PapelUsuario.GERENTE) {
            throw new RegraDeNegocioException("Usuário não permitido!");
        }

        Pageable pageable = criarPageable(page, size);
        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(23, 59, 59);

        List<Reserva> reservas = reservaRepository.buscarReservasParaRelatorio(StatusReserva.CHECKOUT, inicio, fim);

        BigDecimal valorTotal = BigDecimal.ZERO;
        int quantidade = 0;

        for (Reserva r : reservas) {

            if (r.getPagamento().equals(pagamento)) {

                long diarias = ChronoUnit.DAYS.between(
                        r.getDataInicio(),
                        r.getDataFim()
                );

                BigDecimal valorReserva =
                        r.getValorDiaria()
                                .multiply(BigDecimal.valueOf(diarias));

                valorTotal = valorTotal.add(valorReserva);
                quantidade++;
            }
        }

        RelatorioFormaPagamentoDTO dto = new RelatorioFormaPagamentoDTO(pagamento, quantidade, valorTotal);

        List<RelatorioFormaPagamentoDTO> lista = List.of(dto);

        return new PageImpl<>(
                lista,
                pageable,
                1
        );
    }

    public Usuario autenticar(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário inválido!"));

        if (!passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new RegraDeNegocioException("Senha inválida!");
        }
        return usuario;
    }

    public Pageable criarPageable(int page, int size) {
        return PageRequest.of(
                page,
                size
        );
    }

    public RelatorioFaturamentoDTO gerarRelatorioFaturamento(String email, String senha, LocalDate dataInicio, LocalDate dataFim) {
        Usuario usuario = autenticar(email, senha);

        if (usuario.getPapel() != PapelUsuario.GERENTE) {
            throw new RegraDeNegocioException("Usuário não permitido!");
        }

        if (dataInicio.isAfter(dataFim)) {
            throw new RegraDeNegocioException("A data de início não pode ser após a data final!");
        }

        List<Reserva> reservas = reservaRepository.buscarReservasPeriodo(dataInicio, dataFim);
        BigDecimal totalBruto = BigDecimal.ZERO;
        BigDecimal totalMultasCancelamento = BigDecimal.ZERO;
        BigDecimal totalMultasCheckout = BigDecimal.ZERO;
        BigDecimal totalDescontos = BigDecimal.ZERO;
        BigDecimal totalLiquido;

        for (Reserva r : reservas) {
            if (r.getStatus().equals(StatusReserva.CANCELADO)) {
                if (r.getCancelamento() != null && r.getCancelamento().getMulta() != null) {
                    BigDecimal multaCancelamento = r.getCancelamento().getMulta();
                    totalMultasCancelamento = totalMultasCancelamento.add(multaCancelamento);
                }
                continue;
            }

            if (r.getStatus() == StatusReserva.CHECKOUT_COM_MULTA && r.getMulta() != null) {
                BigDecimal multaCheckout = r.getMulta();
                totalMultasCheckout = totalMultasCheckout.add(multaCheckout);
            }

            LocalDate dataAtual = r.getDataInicio();
            LocalDate dataFinal = r.getDataFim();

            while (dataAtual.isBefore(dataFinal)) {

                DayOfWeek dia = dataAtual.getDayOfWeek();

                totalBruto = totalBruto.add(r.getValorDiaria());

                if (dia != DayOfWeek.FRIDAY
                        && dia != DayOfWeek.SATURDAY
                        && dia != DayOfWeek.SUNDAY) {

                    BigDecimal desconto = r.getValorDiaria().multiply(BigDecimal.valueOf(0.20));
                    totalDescontos = totalDescontos.add(desconto);
                }

                dataAtual = dataAtual.plusDays(1);
            }
        }

        totalBruto = totalBruto.add(totalMultasCheckout);
        totalBruto = totalBruto.add(totalMultasCancelamento);
        totalLiquido = totalBruto.subtract(totalDescontos);

        return new RelatorioFaturamentoDTO(totalBruto, totalDescontos, totalLiquido);
    }

    public Page<RelatorioHistoricoHospedeDTO> gerarRelatorioReservasPorHospede(
            String email, String senha, Long hospedeId, int page, int size) {

        Usuario usuario = autenticar(email, senha);

        if (usuario.getPapel() != PapelUsuario.GERENTE && usuario.getPapel() != PapelUsuario.RECEPCIONISTA) {
            throw new RegraDeNegocioException("Usuário não permitido!");
        }

        if (!hospedeRepository.existsById(hospedeId)) {
            throw new RecursoNaoEncontradoException("Hospede não encontrado!");
        }

        List<Reserva> reservas = reservaRepository.buscarHistoricoPorHospede(hospedeId);
        List<RelatorioHistoricoHospedeDTO> relatorio = new ArrayList<>();
        BigDecimal valorPago;

        for (Reserva r : reservas) {
            if (!r.getStatus().equals(StatusReserva.RESERVADO)) {
                valorPago = calcularValorReserva(r);
                String categoria = r.getReservaQuarto().isEmpty()
                        ? null
                        : r.getReservaQuarto()
                        .getFirst()
                        .getQuarto()
                        .getCategoria()
                        .getNome();

                relatorio.add(
                        new RelatorioHistoricoHospedeDTO(
                                r.getDataInicio(),
                                r.getDataFim(),
                                categoria,
                                r.getStatus(),
                                valorPago
                        )
                );
            }
        }

        Pageable pageable = criarPageable(page, size);
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), relatorio.size());

        List<RelatorioHistoricoHospedeDTO> pagina = relatorio.subList(start, end);

        return new PageImpl<>(
                pagina,
                pageable,
                relatorio.size()
        );
    }

    private BigDecimal calcularValorReserva(Reserva r) {
        BigDecimal total = BigDecimal.ZERO;

        if (r.getStatus().equals(StatusReserva.CANCELADO)) {
            if (r.getCancelamento() != null && r.getCancelamento().getMulta() != null) {
                BigDecimal multaCancelamento = r.getCancelamento().getMulta();
                total = total.add(multaCancelamento);
            }
            return total;
        }

        if (r.getStatus() == StatusReserva.CHECKOUT_COM_MULTA && r.getMulta() != null) {
            BigDecimal multaCheckout = r.getMulta();
            total = total.add(multaCheckout);
        }

        long dias = ChronoUnit.DAYS.between(
                r.getDataInicio(),
                r.getDataFim()
        );

        total = r.getValorDiaria().multiply(BigDecimal.valueOf(dias));

        return total;
    }

    public List<RelatorioUsoCategoriaDTO> gerarRelatorioUsoCategoria(String email, String senha, LocalDate dataInicio, LocalDate dataFim) {
        Usuario usuario = autenticar(email, senha);

        if (usuario.getPapel() != PapelUsuario.GERENTE) {
            throw new RegraDeNegocioException("Usuário não permitido!");
        }

        List<StatusReserva> statusConcluidos = List.of(
                StatusReserva.CHECKOUT, StatusReserva.CHECKOUT_COM_MULTA);

        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(23,59,59);

        List<Reserva> reservas =
                reservaRepository.buscarReservasConcluidas(
                        statusConcluidos,
                        inicio,
                        fim
                );

        if (reservas.isEmpty()) {
            return List.of();
        }

        Map<CategoriaQuarto, Long> totalQuartosPorCategoria =
                quartoRepository.findAll().stream()
                        .collect(Collectors.groupingBy(
                                Quarto::getCategoria,
                                Collectors.counting()
                        ));

        Map<CategoriaQuarto, Long> quartosOcupadosPorCategoria = new HashMap<>();

        for (Reserva reserva : reservas) {
            for (ReservaQuarto reservaQuarto : reserva.getReservaQuarto()) {
                CategoriaQuarto categoria = reservaQuarto
                        .getQuarto()
                        .getCategoria();

                quartosOcupadosPorCategoria.merge(categoria, 1L, Long::sum);
            }
        }

        List<RelatorioUsoCategoriaDTO> relatorio = new ArrayList<>();

        for (Map.Entry<CategoriaQuarto, Long> entry : quartosOcupadosPorCategoria.entrySet()) {
            CategoriaQuarto categoria = entry.getKey();
            long quartosOcupados = entry.getValue();
            long totalQuartos = totalQuartosPorCategoria.getOrDefault(categoria, 0L);

            BigDecimal taxaOcupacao = totalQuartos == 0
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(quartosOcupados)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            BigDecimal.valueOf(totalQuartos),
                            2,
                            RoundingMode.HALF_UP
                    );

            relatorio.add(
                    new RelatorioUsoCategoriaDTO(
                            categoria.getNome(),
                            quartosOcupados,
                            taxaOcupacao
                    )
            );
        }

        return relatorio;
    }
}
