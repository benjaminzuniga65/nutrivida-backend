package cl.duoc.nutrivida;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integración: levantan la aplicación completa (controladores + seguridad + JPA)
 * contra una base H2 en memoria y hacen peticiones HTTP reales con MockMvc.
 * Se ejecutan con: mvn test   (o clic derecho > Run en IntelliJ)
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NutrividaApiIntegrationTest {

    private static final String PLAN_NUEVO = """
            {
              "nombre": "Plan Prueba Integración",
              "descripcion": "Plan creado desde una prueba automatizada",
              "precio": 21000,
              "categoria": "peso",
              "modalidad": "online",
              "duracion": 30,
              "infoAdicional": ""
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ---------- Autenticación ----------

    @Test
    void loginCorrectoEntregaAccessYRefreshToken() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciales("admin@duocuc.cl", "Admin1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("ADMIN"))
                .andExpect(jsonPath("$.usuario.contrasena").doesNotExist());
    }

    @Test
    void loginConContrasenaIncorrectaResponde401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciales("admin@duocuc.cl", "Incorrecta1")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));
    }

    @Test
    void elRefreshTokenRenuevaLaSesionYSoloSirveUnaVez() throws Exception {
        JsonNode login = login("paciente@gmail.com", "Paciente123");
        String refresh = login.get("refreshToken").asText();
        String cuerpo = "{\"refreshToken\":\"" + refresh + "\"}";

        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        // Rotación: el mismo refresh token ya no sirve
        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meSinTokenResponde401YConTokenDevuelveElUsuario() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());

        String token = login("paciente@gmail.com", "Paciente123").get("accessToken").asText();
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("paciente@gmail.com"))
                .andExpect(jsonPath("$.rol").value("USER"));
    }

    @Test
    void unTokenAlteradoEsRechazado() throws Exception {
        String token = login("paciente@gmail.com", "Paciente123").get("accessToken").asText();
        String alterado = token.substring(0, token.length() - 3) + "abc";

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + alterado))
                .andExpect(status().isUnauthorized());
    }

    // ---------- Planes y roles ----------

    @Test
    void elCatalogoEsPublico() throws Exception {
        mockMvc.perform(get("/api/planes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(4)));
    }

    @Test
    void crearPlanSinTokenResponde401YConRolUserResponde403() throws Exception {
        mockMvc.perform(post("/api/planes").contentType(MediaType.APPLICATION_JSON).content(PLAN_NUEVO))
                .andExpect(status().isUnauthorized());

        String tokenUser = login("paciente@gmail.com", "Paciente123").get("accessToken").asText();
        mockMvc.perform(post("/api/planes")
                        .header("Authorization", "Bearer " + tokenUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PLAN_NUEVO))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminHaceElCrudCompletoDeUnPlan() throws Exception {
        String token = "Bearer " + login("admin@duocuc.cl", "Admin1234").get("accessToken").asText();

        // CREATE
        String creado = mockMvc.perform(post("/api/planes")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PLAN_NUEVO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imagen").value("/img/plan-generico.svg"))
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(creado).get("id").asLong();

        // READ
        mockMvc.perform(get("/api/planes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Plan Prueba Integración"));

        // UPDATE
        mockMvc.perform(put("/api/planes/" + id)
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PLAN_NUEVO.replace("21000", "23000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(23000));

        // DELETE
        mockMvc.perform(delete("/api/planes/" + id).header("Authorization", token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/planes/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void unPlanConDatosInvalidosResponde400ConLosCampos() throws Exception {
        String token = "Bearer " + login("admin@duocuc.cl", "Admin1234").get("accessToken").asText();
        String invalido = PLAN_NUEVO.replace("21000", "500").replace("\"duracion\": 30", "\"duracion\": 5");

        mockMvc.perform(post("/api/planes")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.precio").exists())
                .andExpect(jsonPath("$.errores.duracion").exists());
    }

    // ---------- Reservas ----------

    @Test
    void unUsuarioReservaYElTotalLoCalculaElBackend() throws Exception {
        String token = "Bearer " + login("paciente@gmail.com", "Paciente123").get("accessToken").asText();
        JsonNode planes = objectMapper.readTree(
                mockMvc.perform(get("/api/planes")).andReturn().getResponse().getContentAsString());
        JsonNode primerPlan = planes.get(0);
        long planId = primerPlan.get("id").asLong();
        int precio = primerPlan.get("precio").asInt();

        String reserva = "{\"medioPago\":\"debito\",\"items\":[{\"planId\":" + planId + ",\"sesiones\":2}]}";
        String respuesta = mockMvc.perform(post("/api/reservas")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reserva))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"))
                .andReturn().getResponse().getContentAsString();

        assertThat(objectMapper.readTree(respuesta).get("total").asInt()).isEqualTo(precio * 2);

        mockMvc.perform(get("/api/reservas/mias").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correoUsuario").value("paciente@gmail.com"));
    }

    @Test
    void soloAdminPuedeVerTodasLasReservasYLosUsuarios() throws Exception {
        String tokenUser = "Bearer " + login("paciente@gmail.com", "Paciente123").get("accessToken").asText();
        String tokenAdmin = "Bearer " + login("admin@duocuc.cl", "Admin1234").get("accessToken").asText();

        mockMvc.perform(get("/api/reservas").header("Authorization", tokenUser)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/usuarios").header("Authorization", tokenUser)).andExpect(status().isForbidden());

        mockMvc.perform(get("/api/reservas").header("Authorization", tokenAdmin)).andExpect(status().isOk());
        mockMvc.perform(get("/api/usuarios").header("Authorization", tokenAdmin)).andExpect(status().isOk());
    }

    // ---------- Utilidades ----------

    private JsonNode login(String correo, String contrasena) throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciales(correo, contrasena)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(respuesta);
    }

    private String credenciales(String correo, String contrasena) {
        return "{\"correo\":\"" + correo + "\",\"contrasena\":\"" + contrasena + "\"}";
    }
}
