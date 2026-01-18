package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.CancelamentoDTO;
import br.ifs.edu.cads.api.hotel.entity.Cancelamento;
import br.ifs.edu.cads.api.hotel.entity.Reserva;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.CancelamentoRepository;
import br.ifs.edu.cads.api.hotel.repository.ReservaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CancelamentoService {

    private final CancelamentoRepository cancelamentoRepository;
    private final ReservaRepository reservaRepository;


    public CancelamentoService(CancelamentoRepository cancelamentoRepository, ReservaRepository reservaRepository) {
        this.cancelamentoRepository = cancelamentoRepository;
        this.reservaRepository = reservaRepository;
    }

    public CancelamentoDTO toDTO (Cancelamento cancelamento){
        Long reservaId = cancelamento.getReserva() != null ? cancelamento.getReserva().getId() : null;
        return new CancelamentoDTO(cancelamento.getId(), cancelamento.getMotivo(), cancelamento.getDataCancelamento(), reservaId);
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
        return cancelamento;
    }

    @Transactional
    public CancelamentoDTO cancelarReserva (CancelamentoDTO cDTO) {
        Cancelamento c = fromDTO(cDTO);
        cancelamentoRepository.save(c);

        return toDTO(c);
    }
}
