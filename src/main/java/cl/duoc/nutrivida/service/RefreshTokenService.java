package cl.duoc.nutrivida.service;

import cl.duoc.nutrivida.exception.TokenInvalidoException;
import cl.duoc.nutrivida.model.RefreshToken;
import cl.duoc.nutrivida.model.Usuario;
import cl.duoc.nutrivida.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Manejo de los refresh tokens guardados en la tabla "refresh_tokens".
 * Se usan métodos llamados desde AuthService / UsuarioService, que abren la transacción.
 */
@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long diasDeValidez;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${jwt.refresh-expiracion-dias}") long diasDeValidez) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.diasDeValidez = diasDeValidez;
    }

    /** Crea un refresh token aleatorio (UUID) para el usuario. */
    public RefreshToken crear(Usuario usuario) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUsuario(usuario);
        refreshToken.setExpiracion(LocalDateTime.now().plusDays(diasDeValidez));
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Valida el refresh token y lo BORRA (rotación: cada refresh token sirve una sola vez).
     * Devuelve el dueño del token para emitirle tokens nuevos.
     */
    public Usuario consumir(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new TokenInvalidoException("La sesión ya no es válida, inicia sesión nuevamente"));

        refreshTokenRepository.delete(refreshToken);

        if (refreshToken.getExpiracion().isBefore(LocalDateTime.now())) {
            throw new TokenInvalidoException("La sesión expiró, inicia sesión nuevamente");
        }
        return refreshToken.getUsuario();
    }

    /** Cierre de sesión: elimina el refresh token (si existe). */
    public void revocar(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(refreshTokenRepository::delete);
    }

    /** Elimina todas las sesiones de un usuario (al borrarlo o cambiarle el rol). */
    public void revocarTodos(Usuario usuario) {
        refreshTokenRepository.deleteByUsuario(usuario);
    }
}
