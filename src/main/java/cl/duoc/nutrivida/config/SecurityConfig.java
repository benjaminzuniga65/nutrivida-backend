package cl.duoc.nutrivida.config;

import cl.duoc.nutrivida.dto.ErrorRespuesta;
import cl.duoc.nutrivida.security.JwtAuthFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Configuración de seguridad: aquí están TODAS las reglas de acceso por rol.
 *
 *  - Sin sesiones de servidor (STATELESS): cada petición se valida con su JWT.
 *  - CSRF desactivado: no usamos cookies de sesión, el token viaja en el header.
 *  - CORS: solo el frontend de Vite (localhost:5173) puede llamar a la API.
 *  - 401 = no hay token o es inválido/expirado · 403 = el rol no tiene permiso.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final ObjectMapper objectMapper;

    @Value("${cors.origenes-permitidos}")
    private String[] origenesPermitidos;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, ObjectMapper objectMapper) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        // Públicos: página de error, Swagger y autenticación
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/login", "/api/auth/registro",
                                "/api/auth/refresh", "/api/auth/logout").permitAll()

                        // Catálogo: cualquiera puede verlo; solo ADMIN crea, edita y elimina
                        .requestMatchers(HttpMethod.GET, "/api/planes", "/api/planes/**").permitAll()
                        .requestMatchers("/api/planes", "/api/planes/**").hasRole("ADMIN")

                        // Reservas: USER y ADMIN reservan y ven las suyas; el resto solo ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/reservas").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reservas/mias").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/reservas", "/api/reservas/**").hasRole("ADMIN")

                        // Gestión de usuarios: solo ADMIN
                        .requestMatchers("/api/usuarios", "/api/usuarios/**").hasRole("ADMIN")

                        // Todo lo demás (por ejemplo GET /api/auth/me) exige un token válido
                        .anyRequest().authenticated())
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((request, response, e) -> escribirError(response, 401,
                                "Debes iniciar sesión: el token no existe, es inválido o expiró"))
                        .accessDeniedHandler((request, response, e) -> escribirError(response, 403,
                                "No tienes permisos para acceder a este recurso")))
                // Nuestro filtro JWT corre antes del filtro de login por formulario de Spring
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** BCrypt: genera un hash distinto cada vez (usa "sal") y es lento a propósito. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Lo usa AuthService para validar correo + contraseña en el login. */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuracion) throws Exception {
        return configuracion.getAuthenticationManager();
    }

    /** CORS: qué orígenes, métodos y headers acepta la API. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList(origenesPermitidos));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", config);
        return fuente;
    }

    private void escribirError(HttpServletResponse response, int estado, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), ErrorRespuesta.de(estado, mensaje));
    }
}
