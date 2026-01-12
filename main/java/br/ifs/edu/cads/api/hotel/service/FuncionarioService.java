package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.FuncionarioDTO;
import br.ifs.edu.cads.api.hotel.entity.Funcionario;
import br.ifs.edu.cads.api.hotel.entity.Usuario;
import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.FuncionarioRepository;
import br.ifs.edu.cads.api.hotel.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;
    private final UsuarioRepository usuarioRepository;

    public FuncionarioService(FuncionarioRepository funcionarioRepository, UsuarioRepository usuarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public FuncionarioDTO toDTO(Funcionario f){
        Long usuarioId = f.getUsuario() != null ? f.getUsuario().getId() : null;

        return new FuncionarioDTO(f.getFuncId(), f.getNome(), f.getCpf(), f.getDataNascimento(), f.getTelefone(), f.getDataAdmissao(), f.getDataDemissao(), f.getDataPromocao(), usuarioId);
    }

    public FuncionarioDTO buscarPorId(Long id){
        Funcionario f = funcionarioRepository.findById(id)
                .orElseThrow(()-> new RecursoNaoEncontradoException("id não encontrado!"));

        return toDTO(f);
    }

    public FuncionarioDTO buscarPorCPF(String cpf){
        Funcionario f = funcionarioRepository.findByCpf(cpf)
                .orElseThrow(()-> new RecursoNaoEncontradoException("CPF não encontrado!"));

        return toDTO(f);
    }

    public FuncionarioDTO buscarPorTelefone(String tel){
        Funcionario f = funcionarioRepository.findByTelefone(tel)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Telefone não encontrado!"));

        return toDTO(f);
    }

    public List<FuncionarioDTO> ListarPorDataAdmissao(LocalDate dataAdmissao){

        return funcionarioRepository.findByDataAdmissao(dataAdmissao)
                .stream()
                .map(this::toDTO)
                .toList();

    }

    public List<FuncionarioDTO> ListarPorDataDemissao(LocalDate datademissao){

        return funcionarioRepository.findByDataDemissao(datademissao)
                .stream()
                .map(this::toDTO)
                .toList();

    }

    public List<FuncionarioDTO> ListarPorDataPromocao(LocalDate dataPromocao){

        return funcionarioRepository.findByDataPromocao(dataPromocao)
                .stream()
                .map(this::toDTO)
                .toList();

    }

    public List<FuncionarioDTO> listartodos(){

        return funcionarioRepository.findAll().stream().map(this::toDTO).toList();
    }

    public Funcionario fromDTO (FuncionarioDTO fDTO){
        Usuario usuario = usuarioRepository.findById(fDTO.usuarioId())
                .orElseThrow(()-> new RecursoNaoEncontradoException("Usuário não encontrado!"));

        return new Funcionario(fDTO.nome(), fDTO.cpf(), fDTO.dataNascimento(), fDTO.telefone(), fDTO.id(), fDTO.dataAdmissao(), fDTO.dataDemissao(), fDTO.dataPromocao(), usuario);
    }

    @Transactional
    public FuncionarioDTO cadastrarGerente(FuncionarioDTO fDTO){
        if (fDTO.id() != null && funcionarioRepository.existsById(fDTO.id())){
            throw new RegraDeNegocioException("Funcionário já existente!");
        }

        Funcionario f = fromDTO(fDTO);

        Usuario u = f.getUsuario();
        u.setPapel(PapelUsuario.GERENTE);
        u.setAtivo(true);
        usuarioRepository.save(u);

        f.setUsuario(u);
        funcionarioRepository.save(f);

        return toDTO(f);
    }
}
