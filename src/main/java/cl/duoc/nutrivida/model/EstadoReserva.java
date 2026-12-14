package cl.duoc.nutrivida.model;

/**
 * Estado de una reserva.
 * CONFIRMADA -> el paciente pagó (pago simulado) y la reserva quedó registrada.
 * ATENDIDA   -> el administrador marcó que las sesiones ya se realizaron.
 * ANULADA    -> el administrador la anuló.
 */
public enum EstadoReserva {
    CONFIRMADA,
    ATENDIDA,
    ANULADA
}
