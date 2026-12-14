package cl.duoc.nutrivida.repository;

import cl.duoc.nutrivida.model.RefreshToken;
import cl.duoc.nutrivida.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Acceso a la tabla "refresh_tokens". */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByUsuario(Usuario usuario);
}
