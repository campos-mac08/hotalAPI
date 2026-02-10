package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.UsuarioDTO;
import br.ifs.edu.cads.api.hotel.entity.Usuario;
import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioDTO toDTO(Usuario u){
        return new UsuarioDTO(u.getId(), u.getEmail(), u.getSenha(),u.getPapel(), u.isAtivo());
    }

    public UsuarioDTO buscarPorId(Long id){
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Usuário não encontrado!"));

        return toDTO(u);
    }

    public UsuarioDTO buscarPorEmail(String email){
        Usuario u = usuarioRepository.findByEmail(email)
                .orElseThrow(()-> new RecursoNaoEncontradoException("E-mail não encontrado!"));

        return toDTO(u);
    }

    public List<UsuarioDTO> buscarPorPapel(PapelUsuario papel){

        return usuarioRepository.findAllByPapel(papel)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<UsuarioDTO> listarTodos(){

        return usuarioRepository.findAll().stream().map(this::toDTO).toList();
    }

    public Usuario fromDTO(UsuarioDTO uDTO){

        return new Usuario(uDTO.id(), uDTO.email(), uDTO.senha(), uDTO.ativo(), uDTO.papel());
    }

    @Transactional
    public UsuarioDTO cadastrar(UsuarioDTO uDTO){
        if (uDTO.id() != null && usuarioRepository.existsById(uDTO.id())){
            throw new RegraDeNegocioException("Usuário já existe!");
        }

        if (usuarioRepository.existsByEmail(uDTO.email())){
            throw new RegraDeNegocioException("E-mail já utilizado!");
        }

        PasswordEncoder encoder = new BCryptPasswordEncoder();
        Usuario u = fromDTO(uDTO);
        String senhaEcrypt = encoder.encode(u.getSenha());
        u.setSenha(senhaEcrypt);
        u.setAtivo(true);
        usuarioRepository.save(u);

        return toDTO(u);
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, UsuarioDTO uDTO) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado!"));

        if (uDTO.id() != null && !usuarioRepository.existsById(id)) {
            u.setId(id);
        }

        if (uDTO.email() != null && !uDTO.email().isBlank()){
            if (!u.getEmail().equals(uDTO.email())) {
                if (usuarioRepository.existsByEmail(uDTO.email())) {
                    throw new RegraDeNegocioException("E-mail já utilizado!");
                }

                u.setEmail(uDTO.email());
            }
        }

        if (uDTO.senha() != null && !uDTO.senha().isBlank()) {
            PasswordEncoder encoder = new BCryptPasswordEncoder();
            String senhaEcrypt = encoder.encode(uDTO.senha());
            u.setSenha(senhaEcrypt);
        }

        usuarioRepository.save(u);
        return toDTO(u);
    }

    @Transactional
    public void deletar(Long id){
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Usuário não contrado!"));

        switch (u.getPapel()) {

            case HOSPEDE -> usuarioRepository.deleteById(id);

            case GERENTE -> {
                if (!u.isAtivo()) {
                    usuarioRepository.deleteById(id);
                } else {
                    u.setAtivo(false);
                }
            }
            default -> throw new RegraDeNegocioException("Função inválida!");
        }
    }
}
