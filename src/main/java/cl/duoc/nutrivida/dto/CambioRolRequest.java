package cl.duoc.nutrivida.dto;

import cl.duoc.nutrivida.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Cuerpo para cambiar el rol de un usuario (solo ADMIN). */
public record CambioRolRequest(
        @NotNull(message = "El rol es obligatorio (USER o ADMIN)")
        @Schema(example = "ADMIN")
        Rol rol
) {
}
