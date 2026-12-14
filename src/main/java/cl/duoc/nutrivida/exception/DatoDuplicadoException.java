package cl.duoc.nutrivida.exception;

/** Se lanza cuando se intenta crear algo que ya existe, p. ej. un correo repetido (responde 409). */
public class DatoDuplicadoException extends RuntimeException {
    public DatoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
