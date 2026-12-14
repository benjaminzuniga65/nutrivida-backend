package cl.duoc.nutrivida.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Un plan del carrito: cuál y cuántas sesiones. El precio NO viaja: lo pone el backend. */
public record ItemReservaRequest(
        @NotNull(message = "Falta el id del plan")
        @Schema(example = "1")
        Long planId,

        @NotNull(message = "Falta la cantidad de sesiones")
        @Min(value = 1, message = "Debe reservar al menos 1 sesión")
        @Max(value = 20, message = "No se pueden reservar más de 20 sesiones de un plan")
        @Schema(example = "2")
        Integer sesiones
) {
}
