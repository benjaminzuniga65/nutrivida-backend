package cl.duoc.nutrivida.controller;

import cl.duoc.nutrivida.model.Plan;
import cl.duoc.nutrivida.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** CRUD del catálogo. GET es público; POST, PUT y DELETE exigen rol ADMIN (ver SecurityConfig). */
@RestController
@RequestMapping("/api/planes")
@Tag(name = "2. Planes", description = "CRUD del catálogo de planes nutricionales")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    @Operation(summary = "Listar planes (público)")
    public List<Plan> listar() {
        return planService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un plan por id (público)")
    @ApiResponse(responseCode = "200", description = "Plan encontrado")
    @ApiResponse(responseCode = "404", description = "No existe un plan con ese id")
    public Plan obtener(@PathVariable Long id) {
        return planService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear un plan (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Plan creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    @ApiResponse(responseCode = "409", description = "Ya existe un plan con ese nombre")
    public ResponseEntity<Plan> crear(@Valid @RequestBody Plan plan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planService.crear(plan));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un plan (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Plan actualizado")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    @ApiResponse(responseCode = "404", description = "No existe un plan con ese id")
    public Plan actualizar(@PathVariable Long id, @Valid @RequestBody Plan plan) {
        return planService.actualizar(id, plan);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un plan (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Plan eliminado")
    @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN")
    @ApiResponse(responseCode = "404", description = "No existe un plan con ese id")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        planService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
