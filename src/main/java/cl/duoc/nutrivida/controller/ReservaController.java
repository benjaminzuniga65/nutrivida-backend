package cl.duoc.nutrivida.controller;

import cl.duoc.nutrivida.dto.CambioEstadoRequest;
import cl.duoc.nutrivida.dto.ReservaDTO;
import cl.duoc.nutrivida.dto.ReservaRequest;
import cl.duoc.nutrivida.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Reservas del carrito. USER/ADMIN crean y ven las suyas; listar todas, cambiar estado y eliminar es solo ADMIN. */
@RestController
@RequestMapping("/api/reservas")
@Tag(name = "3. Reservas", description = "Reservas generadas al pagar el carrito")
@SecurityRequirement(name = "bearerAuth")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    @Operation(summary = "Crear una reserva (USER o ADMIN)",
            description = "El total lo calcula el backend con los precios guardados en la BD.")
    @ApiResponse(responseCode = "201", description = "Reserva creada")
    @ApiResponse(responseCode = "401", description = "Sin token o token expirado")
    @ApiResponse(responseCode = "404", description = "Algún plan del carrito ya no existe")
    public ResponseEntity<ReservaDTO> crear(@Valid @RequestBody ReservaRequest datos,
                                            @Parameter(hidden = true) Authentication autenticacion) {
        ReservaDTO reserva = reservaService.crear(autenticacion.getName(), datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
    }

    @GetMapping("/mias")
    @Operation(summary = "Mis reservas (USER o ADMIN)", description = "Solo las reservas del dueño del token.")
    public List<ReservaDTO> mias(@Parameter(hidden = true) Authentication autenticacion) {
        return reservaService.listarDelUsuario(autenticacion.getName());
    }

    @GetMapping
    @Operation(summary = "Listar todas las reservas (ADMIN)")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    public List<ReservaDTO> listarTodas() {
        return reservaService.listarTodas();
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Cambiar el estado de una reserva (ADMIN)")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    @ApiResponse(responseCode = "404", description = "No existe la reserva")
    public ReservaDTO cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest datos) {
        return reservaService.cambiarEstado(id, datos.estado());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una reserva (ADMIN)")
    @ApiResponse(responseCode = "204", description = "Reserva eliminada")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        reservaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
