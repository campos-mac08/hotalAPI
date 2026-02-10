package br.ifs.edu.cads.api.hotel.service;

import br.ifs.edu.cads.api.hotel.dto.QuartoDTO;
import br.ifs.edu.cads.api.hotel.report.RelatorioOcupacaoDTO;
import br.ifs.edu.cads.api.hotel.entity.CategoriaQuarto;
import br.ifs.edu.cads.api.hotel.entity.Quarto;
import br.ifs.edu.cads.api.hotel.entity.Usuario;
import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import br.ifs.edu.cads.api.hotel.enumeration.StatusQuarto;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import br.ifs.edu.cads.api.hotel.exception.RecursoNaoEncontradoException;
import br.ifs.edu.cads.api.hotel.exception.RegraDeNegocioException;
import br.ifs.edu.cads.api.hotel.repository.CategoriaQuartoRepository;
import br.ifs.edu.cads.api.hotel.repository.QuartoRepository;
import br.ifs.edu.cads.api.hotel.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuartoService {

    private final QuartoRepository quartoRepository;
    private final CategoriaQuartoRepository categoriaQuartoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public QuartoService(QuartoRepository quartoRepository, CategoriaQuartoRepository categoriaQuartoRepository, UsuarioRepository usuarioRepository) {
        this.quartoRepository = quartoRepository;
        this.categoriaQuartoRepository = categoriaQuartoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public QuartoDTO toDTO(Quarto quarto) {
        Long categoriaId = quarto.getCategoria() != null ? quarto.getCategoria().getId() : null;

        return new QuartoDTO(
                quarto.getId(),
                quarto.getNumBloco(),
                quarto.getNumAndar(),
                categoriaId,
                quarto.getStatus()
        );
    }

    public QuartoDTO buscarPorId(Long id) {
        Quarto quarto = quartoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto não encontrado!"));

        return toDTO(quarto);
    }

    public List<QuartoDTO> listarTodos() {
        return quartoRepository.findAll().stream().map(this::toDTO).toList();
    }

    public List<QuartoDTO> listarPorAndar(Integer numAndar) {
        return quartoRepository.findByNumAndar(numAndar).stream().map(this::toDTO).toList();
    }

    public List<QuartoDTO> listarPorBloco(Integer numBloco) {
        return quartoRepository.findByNumBloco(numBloco).stream().map(this::toDTO).toList();
    }

    public Quarto fromDTO(QuartoDTO quartoDTO) {
        CategoriaQuarto cQ = categoriaQuartoRepository.findById(quartoDTO.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada!"));

        Quarto quarto = new Quarto();

        if (quartoDTO.id() != null) {
            quarto.setId(quartoDTO.id());
        }
        quarto.setNumAndar(quartoDTO.andar());
        quarto.setNumBloco(quartoDTO.bloco());
        quarto.setStatus(quartoDTO.status());
        quarto.setCategoria(cQ);

        return quarto;
    }

    public QuartoDTO cadastrar(QuartoDTO quartoDTO) {
        if (quartoDTO.id() != null && quartoRepository.existsById(quartoDTO.id())) {
            throw new RegraDeNegocioException("Quarto já cadastrado!");
        }

        Quarto quarto = fromDTO(quartoDTO);
        quartoRepository.save(quarto);
        return toDTO(quarto);
    }

    public QuartoDTO atualizar(Long id, QuartoDTO quartoDTO) {
        Quarto quarto = quartoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto não encontrado!"));
        CategoriaQuarto cQ = categoriaQuartoRepository.findById(quartoDTO.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada!"));

        if (quartoDTO.id() != null && !quartoRepository.existsById(quartoDTO.id())) {
            quarto.setId(quartoDTO.id());
        }
        quarto.setNumBloco(quartoDTO.bloco());
        quarto.setNumAndar(quartoDTO.andar());
        quarto.setCategoria(cQ);
        if (quartoDTO.status() != null) {
            quarto.setStatus(quartoDTO.status());
        }

        quartoRepository.save(quarto);
        return toDTO(quarto);
    }

    public void deletar(Long id) {
        if (!quartoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Quarto não encontrado!");
        }

        quartoRepository.deleteById(id);
    }

    public Page<RelatorioOcupacaoDTO> gerarRelatorioOcupacao(
            String email,
            String senha,
            String categoria,
            String status,
            int page,
            int size
    ) {

        Usuario usuario = autenticar(email, senha);

        if (usuario.getPapel() != PapelUsuario.GERENTE) {
            throw new RegraDeNegocioException("Usuário não permitido!");
        }

        Pageable pageable = criarPageable(page, size);
        String categoriaQ = (categoria != null) ? categoria.toUpperCase() : null;

        if (categoriaQ != null && !categoriaQuartoRepository.existsByNome(categoriaQ)) {
            throw new RecursoNaoEncontradoException("Categoria não encontrada!");
        }

        try {
            StatusQuarto statusQuarto = StatusQuarto.valueOf(status.toUpperCase());
            return quartoRepository.gerarRelatorioOcupacaoQ(statusQuarto, categoriaQ, pageable);
        } catch (IllegalArgumentException ignored) {

        }

        try {
            StatusReserva statusReserva = StatusReserva.valueOf(status.toUpperCase());
            return quartoRepository.gerarRelatorioOcupacaoR(statusReserva, categoriaQ, pageable);
        } catch (IllegalArgumentException ignored) {

        }

        throw new RegraDeNegocioException("Status informado é inválido!");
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
                Sort.by("numBloco").ascending()
                        .and(Sort.by("numAndar").ascending())
        );
    }
}

