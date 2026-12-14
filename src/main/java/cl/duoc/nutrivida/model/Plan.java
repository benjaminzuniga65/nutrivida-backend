package cl.duoc.nutrivida.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Tabla "planes": el catálogo de planes nutricionales (el "producto" de la tienda).
 * Las validaciones son las mismas reglas del formulario del panel en React,
 * así el backend no confía solo en lo que valida el navegador.
 */
@Entity
@Table(name = "planes")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank(message = "El nombre del plan es obligatorio")
    @Size(min = 3, max = 60, message = "El nombre del plan debe tener entre 3 y 60 caracteres")
    @Column(nullable = false, length = 60)
    @Schema(example = "Plan Nutrición Infantil")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 10, max = 200, message = "La descripción debe tener entre 10 y 200 caracteres")
    @Column(nullable = false, length = 200)
    @Schema(example = "Acompañamiento para niños y adolescentes con foco en hábitos.")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1000, message = "El precio por sesión debe ser de al menos $1000")
    @Max(value = 500000, message = "El precio por sesión no puede superar los $500000")
    @Column(nullable = false)
    @Schema(example = "24000")
    private Integer precio;

    @Size(max = 255)
    @Column(length = 255)
    @Schema(description = "Ruta de la imagen. Si viene vacía se usa la imagen genérica.", example = "/img/plan-generico.svg")
    private String imagen;

    @Size(max = 300, message = "La información adicional no puede superar los 300 caracteres")
    @Column(name = "info_adicional", length = 300)
    @Schema(example = "Incluye minuta familiar y seguimiento mensual.")
    private String infoAdicional;

    @NotBlank(message = "Debe seleccionar la especialidad del plan")
    @Pattern(regexp = "peso|metabolica|deportiva|vegetariana", message = "Especialidad no válida")
    @Column(nullable = false, length = 20)
    @Schema(allowableValues = {"peso", "metabolica", "deportiva", "vegetariana"}, example = "peso")
    private String categoria;

    @NotBlank(message = "Debe seleccionar la modalidad de atención del plan")
    @Pattern(regexp = "presencial|online|ambas", message = "Modalidad no válida")
    @Column(nullable = false, length = 20)
    @Schema(allowableValues = {"presencial", "online", "ambas"}, example = "ambas")
    private String modalidad;

    @NotNull(message = "La duración es obligatoria")
    @Min(value = 15, message = "La duración mínima es de 15 minutos")
    @Max(value = 120, message = "La duración máxima es de 120 minutos")
    @Column(nullable = false)
    @Schema(example = "45")
    private Integer duracion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getPrecio() { return precio; }
    public void setPrecio(Integer precio) { this.precio = precio; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public String getInfoAdicional() { return infoAdicional; }
    public void setInfoAdicional(String infoAdicional) { this.infoAdicional = infoAdicional; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    public Integer getDuracion() { return duracion; }
    public void setDuracion(Integer duracion) { this.duracion = duracion; }
}
