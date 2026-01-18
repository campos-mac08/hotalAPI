package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.entity.Hospede;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HospedeRepository extends JpaRepository<Hospede, Long> {

    Optional<Hospede> findByCpf(String cpf);

    Optional<Hospede> findByUsuarioId(Long usuarioId);

    boolean existsByCpf(String cpf);

    boolean existsByTelefone(String telefone);


}
