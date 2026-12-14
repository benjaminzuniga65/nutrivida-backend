package cl.duoc.nutrivida.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Tabla "detalles_reserva": cada plan reservado dentro de una reserva.
 * Guarda una copia del nombre y del precio al momento de reservar, así el
 * historial no cambia si después el administrador edita o elimina el plan
 * (en ese caso plan queda en NULL, pero el detalle se conserva).
 */
@Entity
@Table(name = "detalles_reserva")
public class DetalleReserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reserva_id", nullable = false)
    private Reserva reserva;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @Column(name = "nombre_plan", nullable = false, length = 60)
    private String nombrePlan;

    @Column(name = "precio_sesion", nullable = false)
    private Integer precioSesion;

    @Column(nullable = false)
    private Integer sesiones;

    @Column(nullable = false)
    private Integer subtotal;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Reserva getReserva() { return reserva; }
    public void setReserva(Reserva reserva) { this.reserva = reserva; }

    public Plan getPlan() { return plan; }
    public void setPlan(Plan plan) { this.plan = plan; }

    public String getNombrePlan() { return nombrePlan; }
    public void setNombrePlan(String nombrePlan) { this.nombrePlan = nombrePlan; }

    public Integer getPrecioSesion() { return precioSesion; }
    public void setPrecioSesion(Integer precioSesion) { this.precioSesion = precioSesion; }

    public Integer getSesiones() { return sesiones; }
    public void setSesiones(Integer sesiones) { this.sesiones = sesiones; }

    public Integer getSubtotal() { return subtotal; }
    public void setSubtotal(Integer subtotal) { this.subtotal = subtotal; }
}
