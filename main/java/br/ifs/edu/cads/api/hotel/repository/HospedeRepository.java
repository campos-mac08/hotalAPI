package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.report.RelatorioHospedesAtivosDTO;
import br.ifs.edu.cads.api.hotel.entity.Hospede;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface HospedeRepository extends JpaRepository<Hospede, Long> {

    Optional<Hospede> findByCpf(String cpf);

    Optional<Hospede> findByUsuarioId(Long usuarioId);

    boolean existsByCpf(String cpf);

    boolean existsByTelefone(String telefone);

    @Query("""
            select new br.ifs.edu.cads.api.hotel.report.RelatorioHospedesAtivosDTO(
            h.nome,
            u.email,
            h.telefone,
            h.cidade.nome,
            h.estado.nome
            )
            from Hospede h
            left join h.usuario u
            where u.ativo is true
            """)
    Page<RelatorioHospedesAtivosDTO> listarHospedesAtivos(
            @Param("paginacao") Pageable pageable
    );


}
