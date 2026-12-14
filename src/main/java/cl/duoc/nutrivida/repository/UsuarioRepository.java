package cl.duoc.nutrivida.repository;

import cl.duoc.nutrivida.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acceso a la tabla "usuarios". JpaRepository ya trae save, findAll, findById, delete...
 * Los métodos de abajo los implementa Spring Data a partir del nombre.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
