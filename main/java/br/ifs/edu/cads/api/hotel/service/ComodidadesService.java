package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.ComodidadesDTO;
import br.ifs.edu.cads.api.hotel.entity.Comodidades;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.ComodidadesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ComodidadesService {

    private final ComodidadesRepository comodidadesRepository;

    public ComodidadesService(ComodidadesRepository comodidadesRepository) {
        this.comodidadesRepository = comodidadesRepository;
    }

    public ComodidadesDTO toDTO(Comodidades comodidades){

        return new ComodidadesDTO(comodidades.getId(), comodidades.getNome(), comodidades.getDescricao());
    }

    public ComodidadesDTO buscarPorId(Long id){
        Comodidades comodidade = comodidadesRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Comodidade não encontrada!"));

        return toDTO(comodidade);
    }

    public ComodidadesDTO buscarPorNome(String nome){
        Comodidades comodidade = comodidadesRepository.findByNome(nome)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Comodidade não encontrada!"));

        return toDTO(comodidade);
    }

    public List<ComodidadesDTO> listarTodas(){

        return comodidadesRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Comodidades fromDTO(ComodidadesDTO comodidadesDTO){
        Comodidades comodidade = new Comodidades(comodidadesDTO.id(), comodidadesDTO.nome(), comodidadesDTO.descricao());

        return comodidade;
    }

    public ComodidadesDTO criar(ComodidadesDTO comodidadesDTO){
        if (comodidadesDTO.id() != null && comodidadesRepository.existsById(comodidadesDTO.id())){
            throw new RegraDeNegocioException("Comodidade já existe!");
        }
        if (comodidadesDTO.nome() != null || !comodidadesDTO.nome().isBlank() && comodidadesRepository.existsByNome(comodidadesDTO.nome())){
            throw new RegraDeNegocioException("Comodidade ja éxiste!");
        }

        Comodidades comodidade = fromDTO(comodidadesDTO);
        comodidadesRepository.save(comodidade);

        return toDTO(comodidade);
    }

    public ComodidadesDTO atualizar(Long id, ComodidadesDTO comodidadesDTO){
        Comodidades comodidade = comodidadesRepository.findById(id)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Comodidade não encontrada!"));

        Comodidades nova = fromDTO(comodidadesDTO);
        if (nova.getId() != null && !comodidadesRepository.existsById(nova.getId())){
            comodidade.setId(nova.getId());
        }
        if (nova.getNome() != null || !nova.getNome().isBlank() && !comodidadesRepository.existsByNome(nova.getNome())){
            comodidade.setNome(nova.getNome());
        }
        if (nova.getDescricao() != null || !nova.getDescricao().isBlank()){
            comodidade.setDescricao(nova.getDescricao());
        }

        comodidadesRepository.save(comodidade);
        return toDTO(comodidade);
    }

    public void deletar(long id){
        if (!comodidadesRepository.existsById(id)){
            throw new RecursoNaoEncontradoException("Comodidade não encontrada!");
        }

        comodidadesRepository.deleteById(id);
    }

}
