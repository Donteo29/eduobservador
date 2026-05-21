package model;

/**
 * Clasifica qué tan grave es una observación.
 *
 * <ul>
 *   <li>{@link #LEVE}      – Situación menor, sin mayor impacto.</li>
 *   <li>{@link #GRAVE}     – Situación sería que requiere atención.</li>
 *   <li>{@link #GRAVISIMA} – Situación muy grave que exige acción inmediata.</li>
 * </ul>
 */
public enum Severidad {
    LEVE,
    GRAVE,
    GRAVISIMA
}
