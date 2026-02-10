package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.CategoriaQuartoDTO;
import br.ifs.edu.cads.api.hotel.entity.CategoriaQuarto;
import br.ifs.edu.cads.api.hotel.entity.Comodidades;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.CategoriaQuartoRepository;
import br.ifs.edu.cads.api.hotel.repository.ComodidadesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaQuartoService {

    private final CategoriaQuartoRepository categoriaQuartoRepository;
    private final ComodidadesRepository comodidadesRepository;

    public CategoriaQuartoService(CategoriaQuartoRepository categoriaQuartoRepository, ComodidadesRepository comodidadesRepository) {
        this.categoriaQuartoRepository = categoriaQuartoRepository;
        this.comodidadesRepository = comodidadesRepository;
    }

    public CategoriaQuartoDTO toDTO(CategoriaQuarto cQ){
        List<Long> cIds = cQ.getComodidades()
                .stream()
                .map(Comodidades::getId)
                .toList();
        return new CategoriaQuartoDTO(cQ.getId(), cQ.getNome(), cQ.getDescricao(), cQ.getMax_hospedes(), cQ.getValorDiaria(), cQ.getPosicao(), cIds);
    }

    public CategoriaQuartoDTO buscarPorId(Long id){
        CategoriaQuarto cQ = categoriaQuartoRepository.findById(id)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Categoria não encontrada!"));

        return toDTO(cQ);
    }

    public CategoriaQuartoDTO buscarPorNome(String nome){
        CategoriaQuarto cQ = categoriaQuartoRepository.findByNome(nome)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Nome não encontrado!"));

        return toDTO(cQ);
    }

    public List<CategoriaQuartoDTO> listarTodos(){
        return categoriaQuartoRepository.findAll().stream().map(this::toDTO).toList();
    }

    public CategoriaQuarto fromDTO(CategoriaQuartoDTO cQDTO){
        List<Comodidades> comodidades = comodidadesRepository.findAllById(cQDTO.comodidadesIds());

        CategoriaQuarto cQ = new CategoriaQuarto();

        if (cQDTO.id() != null){
            cQ.setId(cQDTO.id());
        }
        if (cQDTO.nome() != null && !cQDTO.nome().isBlank()){
            cQ.setNome(cQDTO.nome());
        }
        if (cQDTO.descricao() != null && !cQDTO.descricao().isBlank()){
            cQ.setDescricao(cQDTO.descricao());
        }
        if (cQDTO.max_hospedes() > 0){
            cQ.setMax_hospedes(cQDTO.max_hospedes());
        }
        if (cQDTO.valorDiaria() != null){
            cQ.setValorDiaria(cQ.getValorDiaria());
        }
        if (cQDTO.posicao() != null){
            cQ.setPosicao(cQDTO.posicao());
        }
        cQ.setComodidades(comodidades);

        return cQ;
    }

    public CategoriaQuartoDTO cadastrar(CategoriaQuartoDTO cQDTO){
        if (cQDTO.id() != null && categoriaQuartoRepository.existsById(cQDTO.id())){
            throw new RegraDeNegocioException("Categoria já cadastrada!");
        }

        CategoriaQuarto cQ = fromDTO(cQDTO);
        categoriaQuartoRepository.save(cQ);

        return toDTO(cQ);
    }

    public CategoriaQuartoDTO atualizar(Long id, CategoriaQuartoDTO cQDTO){
        CategoriaQuarto cQ = categoriaQuartoRepository.findById(id)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Categoria não encontrada!"));
        List<Comodidades> comodidades = comodidadesRepository.findAllById(cQDTO.comodidadesIds());

        if (cQDTO.id() != null && !categoriaQuartoRepository.existsById(cQDTO.id())){
            cQ.setId(cQDTO.id());
        }
        if (cQDTO.nome() != null && !cQDTO.nome().isBlank()){
            cQ.setNome(cQDTO.nome());
        }
        if (cQDTO.descricao() != null && !cQDTO.descricao().isBlank()){
            cQ.setDescricao(cQDTO.descricao());
        }
        if (cQDTO.max_hospedes() > 0){
            cQ.setMax_hospedes(cQDTO.max_hospedes());
        }
        if (cQDTO.valorDiaria() != null){
            cQ.setValorDiaria(cQ.getValorDiaria());
        }
        if (cQDTO.posicao() != null){
            cQ.setPosicao(cQDTO.posicao());
        }
        cQ.setComodidades(comodidades);

        return toDTO(cQ);
    }

    public void deletar(Long id){
        if (!categoriaQuartoRepository.existsById(id)){
            throw new RecursoNaoEncontradoException("Categoria não encontrada!");
        }

        categoriaQuartoRepository.deleteById(id);
    }
}
