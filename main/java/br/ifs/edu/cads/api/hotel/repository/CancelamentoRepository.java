package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.entity.Cancelamento;
import br.ifs.edu.cads.api.hotel.entity.Hospede;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface CancelamentoRepository extends JpaRepository<Cancelamento, Long> {

}
