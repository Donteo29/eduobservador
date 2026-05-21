package model;

/**
 * Representa a un estudiante del colegio.
 *
 * <p>Los estudiantes solo pueden consultar sus propias observaciones;
 * no están autorizados a registrar nuevas.</p>
 */
public class Estudiante extends Usuario {

    /** El grado escolar en el que está matriculado. Por ejemplo: "10A". */
    private String grado;

    /** Código interno que identifica al estudiante dentro del colegio. */
    private String codigoEstudiantil;

    /**
     * Crea un nuevo estudiante con todos sus datos.
     *
     * @param id                ID o documento del estudiante.
     * @param nombreCompleto    Nombre completo.
     * @param correo            Correo electrónico.
     * @param grado             Grado escolar, por ejemplo "11B".
     * @param codigoEstudiantil Código interno del colegio.
     */
    public Estudiante(String id, String nombreCompleto, String correo,
                      String grado, String codigoEstudiantil) {
        super(id, nombreCompleto, correo);
        this.grado = grado;
        this.codigoEstudiantil = codigoEstudiantil;
    }

    /** @return El grado escolar del estudiante. */
    public String getGrado() { return grado; }

    /** @return El código estudiantil del colegio. */
    public String getCodigoEstudiantil() { return codigoEstudiantil; }

    /**
     * Actualiza el grado del estudiante.
     *
     * @param grado El nuevo grado.
     */
    public void setGrado(String grado) { this.grado = grado; }

    /**
     * Actualiza el código estudiantil.
     *
     * @param codigoEstudiantil El nuevo código.
     */
    public void setCodigoEstudiantil(String codigoEstudiantil) {
        this.codigoEstudiantil = codigoEstudiantil;
    }

    /** @return Siempre "ESTUDIANTE". */
    @Override
    public String getRol() { return "ESTUDIANTE"; }

    /**
     * Los estudiantes no pueden registrar observaciones.
     *
     * @return Siempre {@code false}.
     */
    @Override
    public boolean puedeRegistrarObservacion() { return false; }
}
