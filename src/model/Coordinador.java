package model;

/**
 * Representa a un coordinador del colegio.
 *
 * <p>El coordinador tiene el mayor nivel de acceso: puede registrar
 * observaciones, consultar historiales, gestionar usuarios y anular
 * observaciones que considere incorrectas.</p>
 */
public class Coordinador extends Usuario {

    /** La dependencia o área administrativa a la que pertenece. */
    private String dependencia;

    /**
     * Crea un nuevo coordinador.
     *
     * @param id             ID o documento.
     * @param nombreCompleto Nombre completo.
     * @param correo         Correo electrónico.
     * @param dependencia    Dependencia institucional, por ejemplo "Rectoría".
     */
    public Coordinador(String id, String nombreCompleto, String correo, String dependencia) {
        super(id, nombreCompleto, correo);
        this.dependencia = dependencia;
    }

    /** @return La dependencia institucional del coordinador. */
    public String getDependencia() { return dependencia; }

    /** @return Siempre "COORDINADOR". */
    @Override
    public String getRol() { return "COORDINADOR"; }

    /**
     * Los coordinadores pueden registrar observaciones.
     *
     * @return Siempre {@code true}.
     */
    @Override
    public boolean puedeRegistrarObservacion() { return true; }
}
