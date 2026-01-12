package br.ifs.edu.cads.api.hotel.repository;

import br.ifs.edu.cads.api.hotel.entity.Pessoa;
import br.ifs.edu.cads.api.hotel.entity.Usuario;
import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail (String email);

    Optional<Usuario> findByPapel(PapelUsuario papel);

    boolean existsByEmail(String email);

    Optional<Usuario> deleteByUsuario(Usuario u);
}
