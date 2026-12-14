package cl.duoc.nutrivida.service;

import cl.duoc.nutrivida.dto.AuthResponse;
import cl.duoc.nutrivida.dto.LoginRequest;
import cl.duoc.nutrivida.dto.RegistroRequest;
import cl.duoc.nutrivida.dto.UsuarioDTO;
import cl.duoc.nutrivida.exception.DatoDuplicadoException;
import cl.duoc.nutrivida.exception.RecursoNoEncontradoException;
import cl.duoc.nutrivida.exception.ReglaNegocioException;
import cl.duoc.nutrivida.exception.TokenInvalidoException;
import cl.duoc.nutrivida.model.Rol;
import cl.duoc.nutrivida.model.Usuario;
import cl.duoc.nutrivida.repository.UsuarioRepository;
import cl.duoc.nutrivida.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/** Lógica de registro, login, renovación de tokens y cierre de sesión. */
@Service
public class AuthService {

    public static final int EDAD_MINIMA = 18;

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(AuthenticationManager authenticationManager, UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    /**
     * Login: Spring Security busca el usuario por correo y compara la contraseña con el hash BCrypt.
     * Si no coincide lanza BadCredentialsException (el manejador global responde 401).
     */
    @Transactional
    public AuthResponse login(LoginRequest datos) {
        String correo = normalizarCorreo(datos.correo());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(correo, datos.contrasena()));

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return emitirTokens(usuario);
    }

    /** Registro de pacientes: siempre quedan con rol USER (nadie puede registrarse como ADMIN). */
    @Transactional
    public UsuarioDTO registrar(RegistroRequest datos) {
        String correo = normalizarCorreo(datos.correo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new DatoDuplicadoException("Ya existe una cuenta registrada con ese correo");
        }

        int edad = Period.between(datos.fenac(), LocalDate.now()).getYears();
        if (edad < EDAD_MINIMA) {
            throw new ReglaNegocioException("Debes ser mayor de 18 años para registrarte");
        }
        if (edad > 120) {
            throw new ReglaNegocioException("Ingresa una fecha de nacimiento válida");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellido(datos.apellido().trim());
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(datos.contrasena()));
        usuario.setFono(datos.fono().trim());
        usuario.setFenac(datos.fenac());
        usuario.setEspecialidad(datos.especialidad());
        usuario.setModalidad(datos.modalidad());
        usuario.setPeso(datos.peso());
        usuario.setEstatura(datos.estatura());
        usuario.setObjetivo(datos.objetivo());
        usuario.setAlergias(datos.alergias() == null ? "" : datos.alergias().trim());
        usuario.setRol(Rol.USER);
        usuario.setFechaRegistro(LocalDateTime.now());

        return UsuarioDTO.desde(usuarioRepository.save(usuario));
    }

    /**
     * Renovación: recibe el refresh token, lo invalida y entrega un access token nuevo
     * y un refresh token nuevo. noRollbackFor: si el token venía expirado igual queda borrado.
     */
    @Transactional(noRollbackFor = TokenInvalidoException.class)
    public AuthResponse renovar(String refreshToken) {
        Usuario usuario = refreshTokenService.consumir(refreshToken);
        return emitirTokens(usuario);
    }

    /** Cierre de sesión: el refresh token deja de servir. */
    @Transactional
    public void cerrarSesion(String refreshToken) {
        refreshTokenService.revocar(refreshToken);
    }

    /** Datos del usuario dueño del token (para "Mi perfil" y para revalidar la sesión al recargar). */
    @Transactional(readOnly = true)
    public UsuarioDTO perfil(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .map(UsuarioDTO::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private AuthResponse emitirTokens(Usuario usuario) {
        String accessToken = jwtService.generarToken(usuario);
        String refreshToken = refreshTokenService.crear(usuario).getToken();
        return new AuthResponse(accessToken, refreshToken, "Bearer",
                jwtService.getExpiracionMs() / 1000, UsuarioDTO.desde(usuario));
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase();
    }
}
