package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.entity.acessories.ReservaQuarto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservaQuartoRepository extends JpaRepository<ReservaQuarto, Long> {

    List<ReservaQuarto> findByQuartoId(Long quartoId);

    boolean existsByQuartoIdAndReservaDataInicioLessThanEqualAndReservaDataFimGreaterThanEqual(
            Long quartoId,
            LocalDate dataFim,
            LocalDate dataInicio
    );

}
