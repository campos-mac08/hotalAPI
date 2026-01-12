package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByHospede(Long hospedeId);

    Optional<Reserva> findByDataInicio(LocalDate dataInicio);

    Optional<Reserva> findByReservaQuarto(Long quartoId);

    boolean existsByReservaQuartoAndDataInicio(Long quartoId, LocalDate dataInicio);

}
