package cl.duoc.nutrivida.exception;

/** Se lanza cuando el refresh token no existe, ya se usó o expiró (responde 401). */
public class TokenInvalidoException extends RuntimeException {
    public TokenInvalidoException(String mensaje) {
        super(mensaje);
    }
}
