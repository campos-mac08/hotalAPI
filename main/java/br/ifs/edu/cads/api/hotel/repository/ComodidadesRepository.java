package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.entity.Comodidades;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ComodidadesRepository extends JpaRepository<Comodidades, Long> {

    Optional<Comodidades> findByNome(String nome);

    boolean existsByNome(String nome);
}
