package cl.duoc.nutrivida.service;

import cl.duoc.nutrivida.dto.ItemReservaRequest;
import cl.duoc.nutrivida.dto.ReservaDTO;
import cl.duoc.nutrivida.dto.ReservaRequest;
import cl.duoc.nutrivida.exception.RecursoNoEncontradoException;
import cl.duoc.nutrivida.exception.ReglaNegocioException;
import cl.duoc.nutrivida.model.DetalleReserva;
import cl.duoc.nutrivida.model.EstadoReserva;
import cl.duoc.nutrivida.model.Plan;
import cl.duoc.nutrivida.model.Reserva;
import cl.duoc.nutrivida.model.Usuario;
import cl.duoc.nutrivida.repository.PlanRepository;
import cl.duoc.nutrivida.repository.ReservaRepository;
import cl.duoc.nutrivida.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lógica de las reservas que se generan al pagar el carrito. */
@Service
public class ReservaService {

    public static final int MAX_SESIONES_POR_PLAN = 20;

    private final ReservaRepository reservaRepository;
    private final PlanRepository planRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(ReservaRepository reservaRepository, PlanRepository planRepository,
                          UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.planRepository = planRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Crea la reserva del usuario autenticado.
     * Regla clave: los precios se leen desde la BD, nunca desde el navegador,
     * así nadie puede modificar el total desde las herramientas del desarrollador.
     */
    @Transactional
    public ReservaDTO crear(String correoUsuario, ReservaRequest datos) {
        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // Si el mismo plan viene repetido se suman sus sesiones
        Map<Long, Integer> sesionesPorPlan = new LinkedHashMap<>();
        for (ItemReservaRequest item : datos.items()) {
            sesionesPorPlan.merge(item.planId(), item.sesiones(), Integer::sum);
        }

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFecha(LocalDateTime.now());
        reserva.setMedioPago(datos.medioPago());
        reserva.setEstado(EstadoReserva.CONFIRMADA);

        int total = 0;
        for (Map.Entry<Long, Integer> entrada : sesionesPorPlan.entrySet()) {
            Plan plan = planRepository.findById(entrada.getKey())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "El plan con id " + entrada.getKey() + " ya no existe en el catálogo"));
            int sesiones = entrada.getValue();
            if (sesiones > MAX_SESIONES_POR_PLAN) {
                throw new ReglaNegocioException("No se pueden reservar más de " + MAX_SESIONES_POR_PLAN
                        + " sesiones de \"" + plan.getNombre() + "\"");
            }

            DetalleReserva detalle = new DetalleReserva();
            detalle.setPlan(plan);
            detalle.setNombrePlan(plan.getNombre());
            detalle.setPrecioSesion(plan.getPrecio());
            detalle.setSesiones(sesiones);
            detalle.setSubtotal(plan.getPrecio() * sesiones);
            reserva.agregarDetalle(detalle);

            total += detalle.getSubtotal();
        }
        reserva.setTotal(total);

        return ReservaDTO.desde(reservaRepository.save(reserva));
    }

    /** "Mis reservas": solo las del usuario autenticado. */
    @Transactional(readOnly = true)
    public List<ReservaDTO> listarDelUsuario(String correoUsuario) {
        return reservaRepository.findByUsuarioCorreoOrderByFechaDesc(correoUsuario)
                .stream().map(ReservaDTO::desde).toList();
    }

    /** Todas las reservas (panel del administrador). */
    @Transactional(readOnly = true)
    public List<ReservaDTO> listarTodas() {
        return reservaRepository.findAllByOrderByFechaDesc()
                .stream().map(ReservaDTO::desde).toList();
    }

    @Transactional
    public ReservaDTO cambiarEstado(Long id, EstadoReserva estado) {
        Reserva reserva = buscar(id);
        reserva.setEstado(estado);
        return ReservaDTO.desde(reservaRepository.save(reserva));
    }

    @Transactional
    public void eliminar(Long id) {
        reservaRepository.delete(buscar(id));
    }

    private Reserva buscar(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la reserva con id " + id));
    }
}
