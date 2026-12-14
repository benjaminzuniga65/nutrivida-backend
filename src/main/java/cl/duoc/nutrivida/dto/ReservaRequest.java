package cl.duoc.nutrivida.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

/** Lo que envía el carrito al confirmar el pago (simulado). */
public record ReservaRequest(
        @NotBlank(message = "Debe seleccionar un medio de pago")
        @Pattern(regexp = "debito|credito|transferencia", message = "Medio de pago no válido")
        @Schema(example = "debito")
        String medioPago,

        @NotEmpty(message = "El carrito está vacío")
        @Valid
        List<ItemReservaRequest> items
) {
}
