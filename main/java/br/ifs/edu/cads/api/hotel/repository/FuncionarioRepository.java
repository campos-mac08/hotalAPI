package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.entity.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {

    Optional<Funcionario> findByCpf(String cpf);

    Optional<Funcionario> findByTelefone(String telefone);

    Optional<Funcionario> findByDataAdmissao(LocalDate dataAdmissao);

    Optional<Funcionario> findByDataDemissao(LocalDate dataDemissao);

    Optional<Funcionario> findByDataPromocao(LocalDate dataPromocao);

    boolean existsByCpf(String cpf);

    boolean existsBytelefone(String telefone);
}
