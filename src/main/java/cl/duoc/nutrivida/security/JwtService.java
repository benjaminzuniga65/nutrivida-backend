package cl.duoc.nutrivida.security;

import cl.duoc.nutrivida.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Crea y verifica los access tokens (JWT).
 *
 * Un JWT tiene 3 partes separadas por puntos: header.payload.firma
 *  - payload: datos del usuario (correo en "sub", rol, nombre) + fecha de emisión (iat) y expiración (exp)
 *  - firma: HMAC-SHA512 con la clave secreta del servidor. Si alguien modifica el payload
 *    (por ejemplo para cambiarse el rol a ADMIN) la firma deja de calzar y el token se rechaza.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMs;

    public JwtService(@Value("${jwt.secreto}") String secretoBase64,
                      @Value("${jwt.expiracion-ms}") long expiracionMs) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.expiracionMs = expiracionMs;
    }

    /** Genera el access token de un usuario. */
    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim("rol", usuario.getRol().name())
                .claim("nombre", usuario.getNombre())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave)
                .compact();
    }

    /**
     * Verifica firma y expiración y devuelve el correo (subject).
     * Lanza JwtException si el token fue alterado, está mal formado o expiró.
     */
    public String obtenerCorreo(String token) throws JwtException {
        return leerClaims(token).getSubject();
    }

    public long getExpiracionMs() {
        return expiracionMs;
    }

    private Claims leerClaims(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
