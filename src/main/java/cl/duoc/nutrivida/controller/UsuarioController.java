package cl.duoc.nutrivida.controller;

import cl.duoc.nutrivida.dto.CambioRolRequest;
import cl.duoc.nutrivida.dto.UsuarioDTO;
import cl.duoc.nutrivida.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Gestión de usuarios. Todo el controlador es solo para ADMIN (ver SecurityConfig). */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "4. Usuarios", description = "Gestión de usuarios y roles (solo ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios (ADMIN)")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    public List<UsuarioDTO> listar() {
        return usuarioService.listar();
    }

    @PutMapping("/{id}/rol")
    @Operation(summary = "Cambiar el rol de un usuario (ADMIN)")
    @ApiResponse(responseCode = "400", description = "Un ADMIN no puede quitarse su propio rol")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    public UsuarioDTO cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRolRequest datos,
                                 @Parameter(hidden = true) Authentication autenticacion) {
        return usuarioService.cambiarRol(id, datos.rol(), autenticacion.getName());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un usuario (ADMIN)", description = "También elimina sus reservas y sesiones.")
    @ApiResponse(responseCode = "204", description = "Usuario eliminado")
    @ApiResponse(responseCode = "400", description = "Un ADMIN no puede eliminar su propia cuenta")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @Parameter(hidden = true) Authentication autenticacion) {
        usuarioService.eliminar(id, autenticacion.getName());
        return ResponseEntity.noContent().build();
    }
}
