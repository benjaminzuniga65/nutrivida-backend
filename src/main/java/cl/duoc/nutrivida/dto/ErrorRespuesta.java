package cl.duoc.nutrivida.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato único de los errores de la API, por ejemplo:
 * { "estado": 400, "mensaje": "Datos inválidos", "errores": { "precio": "..." }, "fecha": "..." }
 * El frontend muestra "mensaje" (y "errores" cuando son de validación).
 */
public record ErrorRespuesta(
        int estado,
        String mensaje,
        Map<String, String> errores,
        LocalDateTime fecha
) {
    public static ErrorRespuesta de(int estado, String mensaje) {
        return new ErrorRespuesta(estado, mensaje, null, LocalDateTime.now());
    }
}
