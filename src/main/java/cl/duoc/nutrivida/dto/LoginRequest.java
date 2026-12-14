package cl.duoc.nutrivida.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Datos que envía el formulario de inicio de sesión. */
public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Schema(example = "admin@duocuc.cl")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Schema(example = "Admin1234")
        String contrasena
) {
}
