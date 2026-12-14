package cl.duoc.nutrivida.controller;

import cl.duoc.nutrivida.dto.AuthResponse;
import cl.duoc.nutrivida.dto.LoginRequest;
import cl.duoc.nutrivida.dto.RefreshRequest;
import cl.duoc.nutrivida.dto.RegistroRequest;
import cl.duoc.nutrivida.dto.UsuarioDTO;
import cl.duoc.nutrivida.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Autenticación", description = "Registro, inicio de sesión (JWT), renovación del token y cierre de sesión")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve el accessToken (JWT, 15 min) y el refreshToken (7 días).")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar un paciente", description = "Crea una cuenta con rol USER.")
    @ApiResponse(responseCode = "201", description = "Cuenta creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o menor de 18 años")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    public ResponseEntity<UsuarioDTO> registrar(@Valid @RequestBody RegistroRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(datos));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el access token",
            description = "Recibe el refreshToken, lo invalida y entrega un accessToken y un refreshToken nuevos (rotación).")
    @ApiResponse(responseCode = "200", description = "Tokens renovados")
    @ApiResponse(responseCode = "401", description = "Refresh token inválido, ya usado o expirado")
    public AuthResponse renovar(@Valid @RequestBody RefreshRequest datos) {
        return authService.renovar(datos.refreshToken());
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión", description = "Elimina el refreshToken de la base de datos.")
    @ApiResponse(responseCode = "204", description = "Sesión cerrada")
    public ResponseEntity<Void> cerrarSesion(@Valid @RequestBody RefreshRequest datos) {
        authService.cerrarSesion(datos.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario autenticado", description = "Requiere el accessToken (USER o ADMIN).")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Datos del usuario dueño del token")
    @ApiResponse(responseCode = "401", description = "Sin token o token expirado")
    public UsuarioDTO perfil(@Parameter(hidden = true) Authentication autenticacion) {
        return authService.perfil(autenticacion.getName());
    }
}
