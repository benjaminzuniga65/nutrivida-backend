package cl.duoc.nutrivida.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Datos del formulario de registro. Las reglas son las mismas de utils/validaciones.js
 * del frontend: se repiten aquí porque el backend nunca debe confiar solo en el navegador.
 */
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñ\\s]+$", message = "El nombre debe contener solo letras")
        @Size(max = 50)
        @Schema(example = "Camila")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñ\\s]+$", message = "El apellido debe contener solo letras")
        @Size(max = 50)
        @Schema(example = "Rojas")
        String apellido,

        @NotBlank(message = "El correo es obligatorio")
        @Pattern(regexp = "^[\\w.+-]+@(gmail|outlook|duocuc)\\.(com|cl)$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "El correo debe ser de dominio @gmail, @outlook o @duocuc, junto al .com o .cl")
        @Schema(example = "camila@gmail.com")
        String correo,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^\\+?\\d{8,12}$", message = "El telefono debe contener solo numeros, ejemplo: +56912345678")
        @Schema(example = "+56911112222")
        String fono,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        @Schema(example = "1998-03-10")
        LocalDate fenac,

        @NotBlank(message = "Debe seleccionar una especialidad de interes")
        @Pattern(regexp = "peso|metabolica|deportiva|vegetariana", message = "Especialidad no válida")
        @Schema(example = "peso")
        String especialidad,

        @NotBlank(message = "Debe seleccionar una modalidad de atencion")
        @Pattern(regexp = "presencial|online", message = "Modalidad no válida")
        @Schema(example = "online")
        String modalidad,

        @NotNull(message = "El peso es obligatorio")
        @DecimalMin(value = "30", message = "El peso debe estar entre 30 y 300 kg")
        @DecimalMax(value = "300", message = "El peso debe estar entre 30 y 300 kg")
        @Schema(example = "65")
        Double peso,

        @NotNull(message = "La estatura es obligatoria")
        @Min(value = 100, message = "La estatura debe estar entre 100 y 250 cm")
        @Max(value = 250, message = "La estatura debe estar entre 100 y 250 cm")
        @Schema(example = "165")
        Integer estatura,

        @NotBlank(message = "Debe seleccionar su objetivo nutricional")
        @Pattern(regexp = "bajar|subir|controlar|rendimiento|habitos", message = "Objetivo no válido")
        @Schema(example = "bajar")
        String objetivo,

        @Size(max = 150, message = "Las alergias o restricciones no pueden superar los 150 caracteres")
        @Schema(example = "")
        String alergias,

        @NotBlank(message = "La contraseña es obligatoria")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{8,}$",
                message = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
        @Schema(example = "Segura123")
        String contrasena
) {
}
