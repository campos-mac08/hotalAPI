package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.report.RelatorioOcupacaoDTO;
import br.ifs.edu.cads.api.hotel.entity.Quarto;
import br.ifs.edu.cads.api.hotel.enumeration.StatusQuarto;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface QuartoRepository extends JpaRepository<Quarto, Long> {

    Optional<Quarto> findByNumAndar(Integer numAndar);

    Optional<Quarto> findByNumBloco(Integer numBloco);

    @Query("""
            select new br.ifs.edu.cads.api.hotel.report.RelatorioOcupacaoDTO(
                    q.id,
                    q.numBloco,
                    q.numAndar,
                    q.categoria.nome,
                    r.status
            )
            from Quarto q
            left join q.reservaQuarto rq
            left join rq.reserva r
                with CURRENT_DATE between r.dataInicio and r.dataFim
            where r.status = :status
                and (:categoria is null or q.categoria.nome = :categoria)
            """)
    Page<RelatorioOcupacaoDTO> gerarRelatorioOcupacaoR(
            @Param("status") StatusReserva status,
            @Param("categoria") String categoria,
            Pageable pageable
    );

    @Query("""
            select new br.ifs.edu.cads.api.hotel.report.RelatorioOcupacaoDTO(
                    q.id,
                    q.numBloco,
                    q.numAndar,
                    q.categoria.nome,
                    q.status
            )
            from Quarto q
            left join q.reservaQuarto rq
            left join rq.reserva r
                with CURRENT_DATE between r.dataInicio and r.dataFim
            where q.status = :status
                and (:categoria is null or q.categoria.nome = :categoria)
            """)
    Page<RelatorioOcupacaoDTO> gerarRelatorioOcupacaoQ(
            @Param("status") StatusQuarto status,
            @Param("categoria") String categoria,
            Pageable pageable
    );
}
