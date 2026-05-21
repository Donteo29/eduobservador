package model;

/**
 * Representa a cualquier persona que usa el sistema: estudiantes,
 * docentes y coordinadores. Todos comparten estos datos básicos.
 *
 * <p>Es abstracta porque nadie es simplemente un "usuario" sin más;
 * siempre es uno de los tres roles concretos.</p>
 */
public abstract class Usuario {

    /** Documento de identidad o código único de la persona. */
    private final String id;

    /** Nombre completo tal como aparece en el sistema. */
    private String nombreCompleto;

    /** Correo electrónico de contacto. */
    private String correo;

    /** Indica si la cuenta está activa. Se desactiva con {@link #deshabilitar()}. */
    private boolean activo = true;

    /**
     * Crea un nuevo usuario con sus datos básicos.
     *
     * @param id             Documento o código único.
     * @param nombreCompleto Nombre completo de la persona.
     * @param correo         Correo electrónico.
     */
    protected Usuario(String id, String nombreCompleto, String correo) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
    }

    /** @return El ID o documento de la persona. */
    public String getId() { return id; }

    /** @return El nombre completo. */
    public String getNombreCompleto() { return nombreCompleto; }

    /** @return El correo electrónico. */
    public String getCorreo() { return correo; }

    /** @return {@code true} si la cuenta está activa. */
    public boolean isActivo() { return activo; }

    /**
     * Actualiza el nombre completo del usuario.
     *
     * @param nombreCompleto El nuevo nombre.
     */
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    /**
     * Actualiza el correo del usuario.
     *
     * @param correo El nuevo correo.
     */
    public void setCorreo(String correo) { this.correo = correo; }

    /**
     * Desactiva la cuenta. El usuario ya no podrá iniciar sesión,
     * pero su información se conserva en el sistema.
     */
    public void deshabilitar() { this.activo = false; }

    /**
     * Indica qué rol tiene este usuario dentro del sistema
     * (por ejemplo, "DOCENTE" o "COORDINADOR").
     *
     * @return El nombre del rol en mayúsculas.
     */
    public abstract String getRol();

    /**
     * Indica si este usuario tiene permiso para registrar observaciones.
     *
     * @return {@code true} si puede registrar observaciones.
     */
    public abstract boolean puedeRegistrarObservacion();
}
