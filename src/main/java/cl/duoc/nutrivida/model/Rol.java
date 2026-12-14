package cl.duoc.nutrivida.model;

/**
 * Roles del sistema.
 * USER  -> paciente: ve el catálogo, reserva planes y ve sus propias reservas.
 * ADMIN -> administrador: además gestiona planes, todas las reservas y los usuarios.
 */
public enum Rol {
    USER,
    ADMIN
}
