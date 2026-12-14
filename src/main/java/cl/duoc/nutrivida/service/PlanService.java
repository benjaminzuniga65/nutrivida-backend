package cl.duoc.nutrivida.service;

import cl.duoc.nutrivida.exception.DatoDuplicadoException;
import cl.duoc.nutrivida.exception.RecursoNoEncontradoException;
import cl.duoc.nutrivida.model.Plan;
import cl.duoc.nutrivida.repository.DetalleReservaRepository;
import cl.duoc.nutrivida.repository.PlanRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Lógica del catálogo de planes (CRUD). */
@Service
public class PlanService {

    /** Imagen por defecto de los planes creados desde el panel (vive en public/img del frontend). */
    public static final String IMAGEN_GENERICA = "/img/plan-generico.svg";

    private final PlanRepository planRepository;
    private final DetalleReservaRepository detalleReservaRepository;

    public PlanService(PlanRepository planRepository, DetalleReservaRepository detalleReservaRepository) {
        this.planRepository = planRepository;
        this.detalleReservaRepository = detalleReservaRepository;
    }

    @Transactional(readOnly = true)
    public List<Plan> listar() {
        return planRepository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Plan obtener(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el plan con id " + id));
    }

    @Transactional
    public Plan crear(Plan datos) {
        String nombre = datos.getNombre().trim();
        if (planRepository.existsByNombreIgnoreCase(nombre)) {
            throw new DatoDuplicadoException("Ya existe un plan llamado \"" + nombre + "\"");
        }
        Plan plan = new Plan();
        copiarDatos(datos, plan);
        plan.setImagen(esVacio(datos.getImagen()) ? IMAGEN_GENERICA : datos.getImagen().trim());
        return planRepository.save(plan);
    }

    @Transactional
    public Plan actualizar(Long id, Plan datos) {
        Plan plan = obtener(id);
        String nombre = datos.getNombre().trim();
        if (planRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new DatoDuplicadoException("Ya existe otro plan llamado \"" + nombre + "\"");
        }
        copiarDatos(datos, plan);
        // La imagen solo cambia si viene una nueva; si no, se conserva la actual
        if (!esVacio(datos.getImagen())) {
            plan.setImagen(datos.getImagen().trim());
        }
        return planRepository.save(plan);
    }

    /**
     * Elimina el plan. Las reservas que lo incluían NO se borran: sus detalles quedan
     * con plan_id en NULL y conservan el nombre y el precio que se pagó.
     */
    @Transactional
    public void eliminar(Long id) {
        Plan plan = obtener(id);
        detalleReservaRepository.desvincularPlan(id);
        planRepository.delete(plan);
    }

    private void copiarDatos(Plan origen, Plan destino) {
        destino.setNombre(origen.getNombre().trim());
        destino.setDescripcion(origen.getDescripcion().trim());
        destino.setPrecio(origen.getPrecio());
        destino.setInfoAdicional(origen.getInfoAdicional() == null ? "" : origen.getInfoAdicional().trim());
        destino.setCategoria(origen.getCategoria());
        destino.setModalidad(origen.getModalidad());
        destino.setDuracion(origen.getDuracion());
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
