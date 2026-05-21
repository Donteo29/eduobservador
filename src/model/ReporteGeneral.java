package model;

/**
 * Contiene un resumen estadístico de todas las observaciones del sistema.
 *
 * <p>Se genera cuando el coordinador solicita el reporte general.
 * No es una entidad que se guarda en la base de datos; es solo
 * un objeto de consulta con los conteos calculados en el momento.</p>
 */
public class ReporteGeneral {

    /** Total de observaciones registradas (activas + anuladas). */
    private final int total;

    /** Cuántas observaciones están actualmente activas. */
    private final long activas;

    /** Cuántas observaciones han sido anuladas. */
    private final long anuladas;

    /** Cuántas observaciones son de tipo académico. */
    private final long academicas;

    /** Cuántas observaciones son de tipo disciplinario. */
    private final long disciplinarias;

    /**
     * Crea el reporte con todos los conteos ya calculados.
     *
     * @param total          Total de observaciones.
     * @param activas        Cuántas están activas.
     * @param anuladas       Cuántas fueron anuladas.
     * @param academicas     Cuántas son académicas.
     * @param disciplinarias Cuántas son disciplinarias.
     */
    public ReporteGeneral(int total, long activas, long anuladas,
                          long academicas, long disciplinarias) {
        this.total          = total;
        this.activas        = activas;
        this.anuladas       = anuladas;
        this.academicas     = academicas;
        this.disciplinarias = disciplinarias;
    }

    /** @return El total de observaciones registradas en el sistema. */
    public int getTotal()              { return total; }

    /** @return Cuántas observaciones están activas. */
    public long getActivas()           { return activas; }

    /** @return Cuántas observaciones fueron anuladas. */
    public long getAnuladas()          { return anuladas; }

    /** @return Cuántas observaciones son de tipo académico. */
    public long getAcademicas()        { return academicas; }

    /** @return Cuántas observaciones son de tipo disciplinario. */
    public long getDisciplinarias()    { return disciplinarias; }
}
