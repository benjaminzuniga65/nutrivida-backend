package cl.duoc.nutrivida.repository;

import cl.duoc.nutrivida.model.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla "planes". */
public interface PlanRepository extends JpaRepository<Plan, Long> {

    /** ¿Existe otro plan con el mismo nombre? (para no duplicar planes) */
    boolean existsByNombreIgnoreCase(String nombre);

    /** Igual que el anterior, pero sin contar el plan que se está editando. */
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
