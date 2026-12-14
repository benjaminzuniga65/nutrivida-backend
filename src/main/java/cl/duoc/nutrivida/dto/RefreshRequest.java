package cl.duoc.nutrivida.dto;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo para renovar el access token o cerrar sesión. */
public record RefreshRequest(
        @NotBlank(message = "El refresh token es obligatorio")
        String refreshToken
) {
}
