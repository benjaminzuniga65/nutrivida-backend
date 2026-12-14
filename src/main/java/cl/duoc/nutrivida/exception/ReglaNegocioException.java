package cl.duoc.nutrivida.exception;

/** Se lanza cuando la petición rompe una regla de la clínica, p. ej. un menor de 18 años (responde 400). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
