package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.report.RelatorioReservaDTO;
import br.ifs.edu.cads.api.hotel.entity.Reserva;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByHospede(Long hospedeId);

    Optional<Reserva> findByDataInicio(LocalDate dataInicio);

    @Query("""
                select new br.ifs.edu.cads.api.hotel.report.RelatorioReservaDTO(
                    r.id,
                    r.hospede.nome,
                    q.categoria.nome,
                    r.dataInicio,
                    r.dataFim,
                    r.status
                )
                from Reserva r
                join r.reservaQuarto rq
                join rq.quarto q
                where r.dataReserva between :dataInicio and :dataFim
    """)
    List<RelatorioReservaDTO> gerarRelatorioReserva(
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim
    );

    @Query("""
            select r
            from Reserva r
            where r.status = :status
                and r.dataCheckout between :dataInicio and :dataFim
    """)
    List<Reserva> buscarReservasParaRelatorio(
            StatusReserva status,
            LocalDateTime dataInicio,
            LocalDateTime dataFim
    );

    @Query("""
            select r
            from Reserva r
            where r.dataInicio  >= :dataInicio
                and r.dataFim <= :dataFim
    """)
    List<Reserva> buscarReservasPeriodo(
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim
    );

    @Query("""
            select r
            from Reserva r
            where r.hospede.hospedeId = :hospedeId
    """)
    List<Reserva> buscarHistoricoPorHospede(
            @Param("hospedeId") Long hospedeId
    );

    @Query("""
            select
            r
            from Reserva r
            join fetch r.reservaQuarto rq
            join fetch rq.quarto
            where r.status in :status
                and r.dataCheckout between :inicio and :fim
""")
    List<Reserva> buscarReservasConcluidas(
            @Param("status") List<StatusReserva> status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );

}
