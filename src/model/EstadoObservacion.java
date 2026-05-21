package model;

/**
 * Indica si una observación sigue vigente o fue anulada.
 *
 * <ul>
 *   <li>{@link #ACTIVA}  – La observación está registrada y es válida.</li>
 *   <li>{@link #ANULADA} – Un coordinador la anuló; ya no tiene efecto.</li>
 * </ul>
 */
public enum EstadoObservacion {
    ACTIVA,
    ANULADA
}
