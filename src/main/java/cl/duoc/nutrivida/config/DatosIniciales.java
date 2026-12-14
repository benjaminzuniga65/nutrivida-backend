package cl.duoc.nutrivida.config;

import cl.duoc.nutrivida.model.Plan;
import cl.duoc.nutrivida.model.Rol;
import cl.duoc.nutrivida.model.Usuario;
import cl.duoc.nutrivida.repository.PlanRepository;
import cl.duoc.nutrivida.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Plan B por si no se ejecutó database/nutrivida.sql:
 * al iniciar, si las tablas están VACÍAS, carga los mismos datos de prueba del script.
 * Si ya hay datos no toca nada (no duplica ni pisa cambios).
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final UsuarioRepository usuarioRepository;
    private final PlanRepository planRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository, PlanRepository planRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.planRepository = planRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(usuario("Administrador", "NutriVida", "admin@duocuc.cl", "Admin1234",
                    "+56912345678", LocalDate.of(1990, 5, 15), "peso", "presencial", 70.0, 170, "habitos", "", Rol.ADMIN));
            usuarioRepository.save(usuario("Paciente", "De Prueba", "paciente@gmail.com", "Paciente123",
                    "+56987654321", LocalDate.of(1995, 9, 20), "deportiva", "online", 78.0, 176, "rendimiento",
                    "Intolerancia a la lactosa", Rol.USER));
            log.info("Usuarios de prueba creados (admin@duocuc.cl / paciente@gmail.com)");
        }

        if (planRepository.count() == 0) {
            planRepository.save(plan("Plan Control de Peso",
                    "Seguimiento progresivo con medición periódica y ajuste de dieta cada sesión.", 25000,
                    "/img/control_de_peso.png",
                    "Incluye control de peso y perímetros, plan alimentario personalizado en formato digital y contacto directo con tu nutricionista entre sesiones para resolver dudas.",
                    "peso"));
            planRepository.save(plan("Plan Enfermedades Metabólicas",
                    "Acompañamiento coordinado con tu médico tratante para diabetes, hipertensión y similares.", 30000,
                    "/img/enfermedad_metabolica.png",
                    "Trabajamos en conjunto con el médico tratante, revisando exámenes y ajustando el plan alimentario a cada tratamiento. Incluye informe de avance mensual.",
                    "metabolica"));
            planRepository.save(plan("Plan Nutrición Deportiva",
                    "Energía y recuperación para tus entrenamientos, adaptado a tu disciplina.", 28000,
                    "/img/nutricion_deportiva.png",
                    "Incluye plan de carga de energía según tu carga de entrenamiento, recomendaciones de hidratación y ajuste según etapa de competencia.",
                    "deportiva"));
            planRepository.save(plan("Plan Vegetariano y Vegano",
                    "Planes completos sin productos de origen animal, cuidando cada nutriente esencial.", 26000,
                    "/img/alimentacion_vegetariana.png",
                    "Incluye control de nutrientes críticos (vitamina B12, hierro, proteína) y recetario base con opciones 100% vegetales.",
                    "vegetariana"));
            log.info("Catálogo inicial de planes creado");
        }
    }

    private Usuario usuario(String nombre, String apellido, String correo, String contrasena, String fono,
                            LocalDate fenac, String especialidad, String modalidad, Double peso, Integer estatura,
                            String objetivo, String alergias, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setApellido(apellido);
        u.setCorreo(correo);
        u.setContrasena(passwordEncoder.encode(contrasena));
        u.setFono(fono);
        u.setFenac(fenac);
        u.setEspecialidad(especialidad);
        u.setModalidad(modalidad);
        u.setPeso(peso);
        u.setEstatura(estatura);
        u.setObjetivo(objetivo);
        u.setAlergias(alergias);
        u.setRol(rol);
        u.setFechaRegistro(LocalDateTime.now());
        return u;
    }

    private Plan plan(String nombre, String descripcion, int precio, String imagen, String info, String categoria) {
        Plan p = new Plan();
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(precio);
        p.setImagen(imagen);
        p.setInfoAdicional(info);
        p.setCategoria(categoria);
        p.setModalidad("ambas");
        p.setDuracion(45);
        return p;
    }
}
