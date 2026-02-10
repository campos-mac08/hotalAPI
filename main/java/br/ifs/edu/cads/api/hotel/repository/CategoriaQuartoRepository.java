package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.entity.CategoriaQuarto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaQuartoRepository extends JpaRepository<CategoriaQuarto, Long> {

    Optional<CategoriaQuarto> findByNome(String nome);

    boolean existsByNome(String nome);
}
