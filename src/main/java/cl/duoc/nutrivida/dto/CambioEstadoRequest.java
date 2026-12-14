package cl.duoc.nutrivida.dto;

import cl.duoc.nutrivida.model.EstadoReserva;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Cuerpo para cambiar el estado de una reserva (solo ADMIN). */
public record CambioEstadoRequest(
        @NotNull(message = "El estado es obligatorio (CONFIRMADA, ATENDIDA o ANULADA)")
        @Schema(example = "ATENDIDA")
        EstadoReserva estado
) {
}
