package cl.duoc.nutrivida.dto;

/**
 * Respuesta del login y de la renovación de tokens.
 *  accessToken      -> JWT corto (15 min) que se manda en "Authorization: Bearer ..."
 *  refreshToken     -> token largo (7 días) para pedir un access token nuevo
 *  expiraEnSegundos -> duración del access token
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tipo,
        long expiraEnSegundos,
        UsuarioDTO usuario
) {
}
