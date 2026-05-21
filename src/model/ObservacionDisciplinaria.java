package model;

import java.time.LocalDate;

/**
 * Una observación relacionada con una falta de convivencia o disciplina,
 * referenciada con el artículo del manual de convivencia que se incumplió.
 */
public class ObservacionDisciplinaria extends Observacion {

    /** El artículo del manual de convivencia que se incumplió. */
    private final String articuloManual;

    /**
     * Crea una nueva observación disciplinaria.
     *
     * @param id             Identificador único.
     * @param fecha          Fecha del evento.
     * @param descripcion    Descripción de lo ocurrido.
     * @param severidad      Nivel de gravedad.
     * @param estudiante     Estudiante involucrado.
     * @param docente        Docente que registra la observación.
     * @param articuloManual Artículo del manual de convivencia (obligatorio).
     * @throws IllegalArgumentException si el artículo está vacío.
     */
    public ObservacionDisciplinaria(String id, LocalDate fecha, String descripcion,
                                    Severidad severidad, Estudiante estudiante,
                                    Docente docente, String articuloManual) {
        super(id, fecha, descripcion, severidad, estudiante, docente);
        this.articuloManual = articuloManual;
        validarEspecifico();
    }

    /**
     * Verifica que el artículo del manual no esté vacío.
     *
     * @throws IllegalArgumentException si el artículo es nulo o vacío.
     */
    @Override
    protected void validarEspecifico() {
        if (articuloManual == null || articuloManual.isBlank())
            throw new IllegalArgumentException("El articulo del manual es obligatorio");
    }

    /** @return La etiqueta "DISCIPLINARIA". */
    @Override
    public String getResumenTipo() { return "DISCIPLINARIA"; }

    /** @return Un texto con el artículo del manual infringido. */
    @Override
    public String getDetalleEspecifico() { return "Articulo manual: " + articuloManual; }
}
