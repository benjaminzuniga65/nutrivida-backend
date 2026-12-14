package cl.duoc.nutrivida.dto;

import cl.duoc.nutrivida.model.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Lo que la API muestra de un usuario. NO incluye la contraseña:
 * por eso nunca se devuelve la entidad Usuario directamente.
 */
public record UsuarioDTO(
        Long id,
        String nombre,
        String apellido,
        String correo,
        String fono,
        LocalDate fenac,
        String especialidad,
        String modalidad,
        Double peso,
        Integer estatura,
        String objetivo,
        String alergias,
        String rol,
        LocalDateTime fechaRegistro
) {
    public static UsuarioDTO desde(Usuario u) {
        return new UsuarioDTO(
                u.getId(), u.getNombre(), u.getApellido(), u.getCorreo(), u.getFono(), u.getFenac(),
                u.getEspecialidad(), u.getModalidad(), u.getPeso(), u.getEstatura(), u.getObjetivo(),
                u.getAlergias(), u.getRol().name(), u.getFechaRegistro());
    }
}
