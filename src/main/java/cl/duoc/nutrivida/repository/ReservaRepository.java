package cl.duoc.nutrivida.repository;

import cl.duoc.nutrivida.model.Reserva;
import cl.duoc.nutrivida.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Acceso a la tabla "reservas". */
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /** Reservas de un usuario, de la más nueva a la más antigua (vista "Mis reservas"). */
    List<Reserva> findByUsuarioCorreoOrderByFechaDesc(String correo);

    /** Todas las reservas, de la más nueva a la más antigua (vista del administrador). */
    List<Reserva> findAllByOrderByFechaDesc();

    List<Reserva> findByUsuario(Usuario usuario);
}
