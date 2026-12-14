package cl.duoc.nutrivida.repository;

import cl.duoc.nutrivida.model.DetalleReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a la tabla "detalles_reserva". */
public interface DetalleReservaRepository extends JpaRepository<DetalleReserva, Long> {

    /**
     * Antes de eliminar un plan, los detalles que lo usaban quedan con plan_id = NULL.
     * El detalle conserva el nombre y el precio, así el historial de reservas no se pierde.
     */
    @Modifying
    @Query("UPDATE DetalleReserva d SET d.plan = null WHERE d.plan.id = :planId")
    int desvincularPlan(@Param("planId") Long planId);
}
