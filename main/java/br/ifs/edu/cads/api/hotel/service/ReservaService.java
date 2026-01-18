package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.ReservaDTO;
import br.ifs.edu.cads.api.hotel.entity.Funcionario;
import br.ifs.edu.cads.api.hotel.entity.Hospede;
import br.ifs.edu.cads.api.hotel.entity.Quarto;
import br.ifs.edu.cads.api.hotel.entity.Reserva;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.FuncionarioRepository;
import br.ifs.edu.cads.api.hotel.repository.HospedeRepository;
import br.ifs.edu.cads.api.hotel.repository.QuartoRepository;
import br.ifs.edu.cads.api.hotel.repository.ReservaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final HospedeRepository hospedeRepository;
    private final QuartoRepository quartoRepository;
    private final FuncionarioRepository funcionarioRepository;

    public ReservaService(ReservaRepository reservaRepository, HospedeRepository hospedeRepository, QuartoRepository quartoRepository, FuncionarioRepository funcionarioRepository) {
        this.reservaRepository = reservaRepository;
        this.hospedeRepository = hospedeRepository;
        this.quartoRepository = quartoRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    public ReservaDTO toDTO(Reserva reserva){
        Long hospedeId = reserva.getHospede() != null ? reserva.getHospede().getHospedeId() : null;
        List<Long> quartosIds = reserva.getReservaQuarto()
                .stream()
                .map(Quarto::getId)
                .toList();
        Long funcionarioId = reserva.getFuncionario() != null ? reserva.getFuncionario().getFuncId() : null;

        return new ReservaDTO(reserva.getId(), quartosIds, hospedeId, funcionarioId ,reserva.getDataInicio(),reserva.getDataFim(), reserva.getPagamento());
    }

    public ReservaDTO buscarPorId(Long id){
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada!"));

        return toDTO(reserva);
    }
    public List<ReservaDTO> buscarPorHospede(Long hospedeId){
        if (!hospedeRepository.existsById(hospedeId)){
            throw new RecursoNaoEncontradoException("Hospede inexistente!");
        }

         return reservaRepository.findByHospede(hospedeId)
                 .stream()
                 .map(this::toDTO)
                 .toList();
    }
    public List<ReservaDTO> buscarPorDataInicio(LocalDate dataInicio){

        return reservaRepository.findByDataInicio(dataInicio)
                .stream()
                .map(this::toDTO)
                .toList();
    }
    public List<ReservaDTO> buscarPorQuarto(Long quartoId){
        if (!quartoRepository.existsById(quartoId)){
            throw new RecursoNaoEncontradoException("Quarto inexistente!");
        }

        return reservaRepository.findByReservaQuarto(quartoId)
                .stream()
                .map(this::toDTO)
                .toList();
    }
    public Reserva fromDTO(ReservaDTO reservaDTO){
        Hospede hospede = hospedeRepository.findById(reservaDTO.hospedeId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Hospede não encontrado!"));
        Set<Quarto> quartos = reservaDTO.quartosIds()
                .stream()
                .map(id -> quartoRepository.findById(id)
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto não encontrado!")))
                .collect(Collectors.toSet());
        Funcionario funcionario = null;

        if (reservaDTO.funcionarioId() != null){
            funcionario = funcionarioRepository.findById(reservaDTO.funcionarioId())
                    .orElseThrow(()-> new RecursoNaoEncontradoException("Funcionário não encontrado!"));
        }

        Reserva reserva = new Reserva(reservaDTO.id(), reservaDTO.dataInicio(), reservaDTO.dataFim(), quartos, hospede,reservaDTO.pagamento());
        reserva.setFuncionario(funcionario);

        return reserva;
    }
    @Transactional
    public ReservaDTO cadastrarReserva(ReservaDTO reservaDTO){
        if (reservaDTO.id() != null && reservaRepository.existsById(reservaDTO.id())){
            throw new RegraDeNegocioException("Reserva já existe!");
        }

        for (Long quartoId : reservaDTO.quartosIds()){
            if (!quartoRepository.existsById(quartoId)){
                throw new RecursoNaoEncontradoException("Quarto não encontrado!");
            }

            boolean ocupado = reservaRepository.existsByReservaQuartoAndDataInicio(quartoId, reservaDTO.dataInicio());

            if (ocupado){
                throw new RegraDeNegocioException("Quarto indisponivél na data informada!");
            }

        }

        Reserva reserva = fromDTO(reservaDTO);
        reserva.setStatus(StatusReserva.RESERVADO);
        reservaRepository.save(reserva);

        return toDTO(reserva);
    }
}
