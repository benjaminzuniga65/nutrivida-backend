package cl.duoc.nutrivida.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación Swagger / OpenAPI.
 * El esquema "bearerAuth" agrega el botón "Authorize" en Swagger UI:
 * ahí se pega el accessToken del login para probar los endpoints protegidos.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API NutriVida",
        version = "1.0",
        description = "API REST de la Clínica Nutricional NutriVida (Temuco). "
                + "1) Ejecuta POST /api/auth/login, 2) copia el accessToken, "
                + "3) presiona Authorize y pégalo para probar los endpoints protegidos."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
