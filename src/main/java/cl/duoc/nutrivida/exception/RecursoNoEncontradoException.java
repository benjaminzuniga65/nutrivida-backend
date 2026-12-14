package cl.duoc.nutrivida.exception;

/** Se lanza cuando se pide algo que no existe (responde 404). */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
