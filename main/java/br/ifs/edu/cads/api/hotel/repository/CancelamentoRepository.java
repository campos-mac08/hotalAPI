package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.report.RelatorioCancelamentoDTO;
import br.ifs.edu.cads.api.hotel.entity.Cancelamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;


public interface CancelamentoRepository extends JpaRepository<Cancelamento, Long> {

    boolean existsByReservaId(Long reservaId);



    @Query("""
        select new br.ifs.edu.cads.api.hotel.report.RelatorioCancelamentoDTO(
            r.hospede.nome, q.categoria.nome, c.dataCancelamento, c.multa
        )
        from Cancelamento c
        join c.reserva r
        join r.reservaQuarto rq
        join rq.quarto q
        where c.dataCancelamento between :dataInicio and :dataFim
           and c.multa > 0
""")
    Page<RelatorioCancelamentoDTO> gerarRelatorioCancelamento(
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim,
            Pageable pageable
    );

}
