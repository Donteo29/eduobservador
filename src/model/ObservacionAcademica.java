package model;

import java.time.LocalDate;

/**
 * Una observación relacionada con el rendimiento o comportamiento
 * académico del estudiante en una asignatura específica.
 */
public class ObservacionAcademica extends Observacion {

    /** La asignatura en la que ocurrió la situación. Por ejemplo: "Matemáticas". */
    private final String asignatura;

    /**
     * Crea una nueva observación académica.
     *
     * @param id          Identificador único.
     * @param fecha       Fecha del evento.
     * @param descripcion Descripción de lo ocurrido.
     * @param severidad   Nivel de gravedad.
     * @param estudiante  Estudiante involucrado.
     * @param docente     Docente que registra la observación.
     * @param asignatura  Asignatura relacionada (obligatoria).
     * @throws IllegalArgumentException si la asignatura está vacía.
     */
    public ObservacionAcademica(String id, LocalDate fecha, String descripcion,
                                Severidad severidad, Estudiante estudiante,
                                Docente docente, String asignatura) {
        super(id, fecha, descripcion, severidad, estudiante, docente);
        this.asignatura = asignatura;
        validarEspecifico();
    }

    /**
     * Verifica que la asignatura no esté vacía.
     *
     * @throws IllegalArgumentException si la asignatura es nula o vacía.
     */
    @Override
    protected void validarEspecifico() {
        if (asignatura == null || asignatura.isBlank())
            throw new IllegalArgumentException("La asignatura es obligatoria");
    }

    /** @return La etiqueta "ACADEMICA". */
    @Override
    public String getResumenTipo() { return "ACADEMICA"; }

    /** @return Un texto con el nombre de la asignatura. */
    @Override
    public String getDetalleEspecifico() { return "Asignatura: " + asignatura; }
}
