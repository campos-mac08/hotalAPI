package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.HospedeDTO;
import br.ifs.edu.cads.api.hotel.entity.Cidade;
import br.ifs.edu.cads.api.hotel.entity.Estado;
import br.ifs.edu.cads.api.hotel.entity.Hospede;
import br.ifs.edu.cads.api.hotel.entity.Usuario;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.CidadeRepository;
import br.ifs.edu.cads.api.hotel.repository.EstadoRepository;
import br.ifs.edu.cads.api.hotel.repository.HospedeRepository;
import br.ifs.edu.cads.api.hotel.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class HospedeService {

    private final HospedeRepository hospedeRepository;
    private final UsuarioRepository usuarioRepository;
    private final CidadeRepository cidadeRepository;
    private final EstadoRepository estadoRepository;

    public HospedeService(HospedeRepository hospedeRepository, UsuarioRepository usuarioRepository, CidadeRepository cidadeRepository, EstadoRepository estadoRepository) {
        this.hospedeRepository = hospedeRepository;
        this.usuarioRepository = usuarioRepository;
        this.cidadeRepository = cidadeRepository;
        this.estadoRepository = estadoRepository;
    }

    public HospedeDTO toDTO(Hospede h){
        Long cidadeId = h.getCidade() != null ? h.getCidade().getId() : null;
        String sigla = h.getEstado() != null ? h.getEstado().getSigla() : null;
        Long usuarioId = h.getUsuario() != null? h.getUsuario().getId() : null;

        return new HospedeDTO(h.getHospedeId(), h.getNome(), h.getCpf(), h.getDataNascimento(), h.getTelefone(), cidadeId, sigla, usuarioId);
    }

    public HospedeDTO bucarPorId(Long id){
        Hospede h = hospedeRepository.findById(id)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Hospede não encontrado!"));

        return toDTO(h);
    }

    public HospedeDTO buscarPorCpf(String cpf){
        Hospede h = hospedeRepository.findByCpf(cpf)
                .orElseThrow(()-> new RecursoNaoEncontradoException("CPF não encontrado!"));

        return toDTO(h);
    }

    public HospedeDTO buscarPorUsuario(Usuario usuario){
        Hospede h = hospedeRepository.findByUsuario(usuario)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Usuário não encontrado!"));

        return toDTO(h);
    }

    public Hospede fromDTO(HospedeDTO hDTO){
        Cidade c = cidadeRepository.findById(hDTO.cidadeId())
                .orElseThrow(()-> new RecursoNaoEncontradoException("Cidade não encontrada!"));

        Estado e = estadoRepository.findById(hDTO.sigla())
                .orElseThrow(()-> new RecursoNaoEncontradoException("Estado não encontrado!"));

        Usuario u = usuarioRepository.findById(hDTO.usuarioId())
                .orElse(null);

        Hospede h = new Hospede(hDTO.nome(), hDTO.cpf(), hDTO.dataNascimento(), hDTO.telefone(), hDTO.id(), c, e, u);

        return h;
    }

    @Transactional
    public HospedeDTO criar(HospedeDTO hDTO){
        if (hospedeRepository.existsById(hDTO.id())){
            throw new RegraDeNegocioException("Hospede já cadastrado!");
        }

        Hospede h = fromDTO(hDTO);
        hospedeRepository.save(h);
        return toDTO(h);
    }

    @Transactional
    public HospedeDTO atualizar(Long id, HospedeDTO hDTO){
        Hospede h = hospedeRepository.findById(id)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Hospede não encontrado!"));

        Hospede novo = fromDTO(hDTO);

        if (novo.getHospedeId() != null && !hospedeRepository.existsById(novo.getHospedeId())){
            h.setHospedeId(novo.getHospedeId());
        }

        if (novo.getNome() != null && novo.getNome().isBlank()){
            h.setNome(novo.getNome());
        }

        if (novo.getCpf() != null && !hospedeRepository.existsByCpf(novo.getCpf())){
            h.setCpf(hDTO.cpf());
        }

        if (novo.getDataNascimento() != null){
            h.setDataNascimento(novo.getDataNascimento());
        }

        if (novo.getTelefone() != null && hospedeRepository.existsByTelefone(novo.getTelefone())){
            h.setTelefone(novo.getTelefone());
        }

        if (novo.getCidade() != null){
            h.setCidade(novo.getCidade());
        }

        if (novo.getEstado() != null){
            h.setEstado(novo.getEstado());
        }

        h.setUsuario(novo.getUsuario());
        hospedeRepository.save(h);
        return toDTO(h);
    }

}
