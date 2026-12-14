package cl.duoc.nutrivida.dto;

import cl.duoc.nutrivida.model.DetalleReserva;
import cl.duoc.nutrivida.model.Reserva;

import java.time.LocalDateTime;
import java.util.List;

/** Lo que la API muestra de una reserva (con sus detalles y el paciente). */
public record ReservaDTO(
        Long id,
        LocalDateTime fecha,
        String medioPago,
        Integer total,
        String estado,
        String correoUsuario,
        String nombreUsuario,
        List<Detalle> detalles
) {
    public record Detalle(Long planId, String nombrePlan, Integer precioSesion, Integer sesiones, Integer subtotal) {
        static Detalle desde(DetalleReserva d) {
            Long planId = d.getPlan() != null ? d.getPlan().getId() : null;
            return new Detalle(planId, d.getNombrePlan(), d.getPrecioSesion(), d.getSesiones(), d.getSubtotal());
        }
    }

    public static ReservaDTO desde(Reserva r) {
        List<Detalle> detalles = r.getDetalles().stream().map(Detalle::desde).toList();
        return new ReservaDTO(
                r.getId(), r.getFecha(), r.getMedioPago(), r.getTotal(), r.getEstado().name(),
                r.getUsuario().getCorreo(),
                r.getUsuario().getNombre() + " " + r.getUsuario().getApellido(),
                detalles);
    }
}
