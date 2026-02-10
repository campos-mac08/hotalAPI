package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.CancelamentoDTO;
import br.ifs.edu.cads.api.hotel.report.RelatorioCancelamentoDTO;
import br.ifs.edu.cads.api.hotel.entity.*;
import br.ifs.edu.cads.api.hotel.entity.acessories.ReservaQuarto;
import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.CancelamentoRepository;
import br.ifs.edu.cads.api.hotel.repository.ReservaRepository;
import br.ifs.edu.cads.api.hotel.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CancelamentoService {

    private final CancelamentoRepository cancelamentoRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    public CancelamentoService(CancelamentoRepository cancelamentoRepository, ReservaRepository reservaRepository, UsuarioRepository usuarioRepository) {
        this.cancelamentoRepository = cancelamentoRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public CancelamentoDTO toDTO (Cancelamento cancelamento){
        Long reservaId = cancelamento.getReserva() != null ? cancelamento.getReserva().getId() : null;
        Long usuarioId = cancelamento.getUsuario() != null ? cancelamento.getUsuario().getId() : null;
        return new CancelamentoDTO(cancelamento.getId(), cancelamento.getMotivo(), cancelamento.getDataCancelamento(), reservaId, usuarioId);
    }
    public CancelamentoDTO buscarPorId(Long id){
        Cancelamento cancelamento = cancelamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cancelamento não encontrado: " + id));

        return toDTO(cancelamento);
    }
    public List<CancelamentoDTO> listarTodos (){
        return cancelamentoRepository.findAll().stream().map(this::toDTO).toList();
    }

    public Cancelamento fromDTO(CancelamentoDTO cancelamentoDTO){
        Cancelamento cancelamento = new Cancelamento();
        cancelamento.setId(cancelamentoDTO.id());
        cancelamento.setMotivo(cancelamentoDTO.motivo());
        cancelamento.setDataCancelamento(cancelamentoDTO.dataCancelamento());

        if (cancelamentoDTO.reservaId() != null){
            Reserva reserva = reservaRepository.findById(cancelamentoDTO.reservaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada!"));

            if (reserva.getStatus() == StatusReserva.CANCELADO){
                throw new RegraDeNegocioException("Reserva já cancelada!");
            }

            reserva.setStatus(StatusReserva.CANCELADO);
            cancelamento.setReserva(reserva);
        }

        if (cancelamentoDTO.usuarioId() != null){
            Usuario usuario = usuarioRepository.findById(cancelamentoDTO.usuarioId())
                    .orElseThrow(()-> new RecursoNaoEncontradoException("Usuário não encontrado!"));

            cancelamento.setUsuario(usuario);
        }

        return cancelamento;
    }

    @Transactional
    public CancelamentoDTO cancelarReserva (CancelamentoDTO cDTO) {

        Cancelamento c = fromDTO(cDTO);
        LocalDateTime inicio = c.getReserva().getDataInicio().atStartOfDay();
        Duration duracao = Duration.between(c.getDataCancelamento(), inicio);
        long horas = duracao.toHours();
        BigDecimal multa = BigDecimal.ZERO;

        if (horas < 72){
            for (ReservaQuarto rq : c.getReserva().getReservaQuarto()){
                multa = multa.add(rq.getQuarto().getCategoria().getValorDiaria());
            }
            c.setMulta(multa);
        }else {
            c.setMulta(multa);
        }
        c.setDataCancelamento(LocalDateTime.now());
        cancelamentoRepository.save(c);

        return toDTO(c);
    }

    public Page<RelatorioCancelamentoDTO> gerarRelatorioCancelamento(
            String email,
            String senha,
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            int page,
            int size
    ) {

        Usuario usuario = autenticar(email, senha);

        if (usuario.getPapel() != PapelUsuario.GERENTE) {
            throw new RegraDeNegocioException("Usuário não permitido!");
        }

        Pageable pageable = criarPageable(page, size);

            return cancelamentoRepository.gerarRelatorioCancelamento(dataInicio, dataFim, pageable);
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
                size,
                Sort.by("multa").descending()
        );
    }
}
