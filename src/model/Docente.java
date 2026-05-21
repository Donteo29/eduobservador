package model;

/**
 * Representa a un docente del colegio.
 *
 * <p>Los docentes pueden registrar observaciones sobre los estudiantes
 * y también consultar el historial de cualquier estudiante.</p>
 */
public class Docente extends Usuario {

    /** El área de enseñanza del docente. Por ejemplo: "Matemáticas". */
    private String area;

    /**
     * Crea un nuevo docente.
     *
     * @param id             ID o documento.
     * @param nombreCompleto Nombre completo.
     * @param correo         Correo electrónico.
     * @param area           Área de enseñanza.
     */
    public Docente(String id, String nombreCompleto, String correo, String area) {
        super(id, nombreCompleto, correo);
        this.area = area;
    }

    /** @return El área de enseñanza del docente. */
    public String getArea() { return area; }

    /**
     * Actualiza el área de enseñanza.
     *
     * @param area El nuevo área.
     */
    public void setArea(String area) { this.area = area; }

    /** @return Siempre "DOCENTE". */
    @Override
    public String getRol() { return "DOCENTE"; }

    /**
     * Los docentes sí pueden registrar observaciones.
     *
     * @return Siempre {@code true}.
     */
    @Override
    public boolean puedeRegistrarObservacion() { return true; }
}
