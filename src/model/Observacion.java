package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa una observación registrada sobre un estudiante.
 *
 * <p>Es la clase base para los dos tipos de observaciones que maneja
 * el sistema: académica y disciplinaria. Contiene todos los datos
 * en común: quién, cuándo, qué y con qué severidad.</p>
 *
 * <p>No se puede instanciar directamente; hay que usar
 * {@link ObservacionAcademica} u {@link ObservacionDisciplinaria}.</p>
 */
public abstract class Observacion {

    /** Identificador único de la observación, generado automáticamente. */
    private final String id;

    /** Fecha en que ocurrió la situación observada. */
    private final LocalDate fecha;

    /** Descripción detallada de lo que pasó. */
    private final String descripcion;

    /** Qué tan grave fue la situación. */
    private final Severidad severidad;

    /** El estudiante sobre quien se registra la observación. */
    private final Estudiante estudiante;

    /** El docente o coordinador que la registró. */
    private final Docente docente;

    /** Estado actual: activa por defecto, puede ser anulada después. */
    private EstadoObservacion estado = EstadoObservacion.ACTIVA;

    /** El coordinador que anuló la observación, si aplica. */
    private Coordinador anuladaPor;

    /** La razón por la que se anuló la observación, si aplica. */
    private String justificacionAnulacion;

    /**
     * Crea una observación con todos los datos obligatorios.
     * Ningún parámetro puede ser nulo ni vacío.
     *
     * @param id          Identificador único.
     * @param fecha       Fecha del evento.
     * @param descripcion Descripción de lo ocurrido (mínimo un carácter).
     * @param severidad   Nivel de gravedad.
     * @param estudiante  Estudiante involucrado.
     * @param docente     Docente que registra la observación.
     * @throws IllegalArgumentException si algún dato no es válido.
     */
    protected Observacion(String id, LocalDate fecha, String descripcion,
                          Severidad severidad, Estudiante estudiante, Docente docente) {
        this.id          = Objects.requireNonNull(id,          "El id es obligatorio");
        this.fecha       = Objects.requireNonNull(fecha,       "La fecha es obligatoria");
        this.descripcion = Objects.requireNonNull(descripcion, "La descripcion es obligatoria").trim();
        this.severidad   = Objects.requireNonNull(severidad,   "La severidad es obligatoria");
        this.estudiante  = Objects.requireNonNull(estudiante,  "El estudiante es obligatorio");
        this.docente     = Objects.requireNonNull(docente,     "El docente es obligatorio");

        if (this.descripcion.isBlank())
            throw new IllegalArgumentException("La descripcion no puede estar vacia");
        if (!this.docente.puedeRegistrarObservacion())
            throw new IllegalArgumentException("El docente no tiene permisos para registrar observaciones");
    }

    /**
     * Cada subclase valida sus propios campos específicos.
     * Se llama al final del constructor de la subclase.
     */
    protected abstract void validarEspecifico();

    /**
     * @return Una etiqueta corta del tipo, como "ACADEMICA" o "DISCIPLINARIA".
     */
    public abstract String getResumenTipo();

    /**
     * @return El detalle específico del tipo, como la asignatura o el artículo del manual.
     */
    public abstract String getDetalleEspecifico();

    /**
     * Anula esta observación. Solo un coordinador puede hacerlo
     * y debe proporcionar una justificación.
     *
     * @param coordinador   El coordinador que autoriza la anulación.
     * @param justificacion La razón de la anulación (no puede estar vacía).
     * @throws IllegalArgumentException si el coordinador es nulo o la justificación está vacía.
     */
    public void anular(Coordinador coordinador, String justificacion) {
        if (coordinador == null)
            throw new IllegalArgumentException("Se requiere coordinador para anular");
        if (justificacion == null || justificacion.isBlank())
            throw new IllegalArgumentException("La justificacion es obligatoria");
        this.estado                 = EstadoObservacion.ANULADA;
        this.anuladaPor             = coordinador;
        this.justificacionAnulacion = justificacion.trim();
    }

    /** @return El ID único de la observación. */
    public String getId()                     { return id; }

    /** @return La fecha en que ocurrió el evento. */
    public LocalDate getFecha()               { return fecha; }

    /** @return La descripción de lo que pasó. */
    public String getDescripcion()            { return descripcion; }

    /** @return El nivel de gravedad. */
    public Severidad getSeveridad()           { return severidad; }

    /** @return El estudiante sobre quien se registró la observación. */
    public Estudiante getEstudiante()         { return estudiante; }

    /** @return El docente que registró la observación. */
    public Docente getDocente()               { return docente; }

    /** @return Si está activa o anulada. */
    public EstadoObservacion getEstado()      { return estado; }

    /** @return El coordinador que la anuló, o {@code null} si sigue activa. */
    public Coordinador getAnuladaPor()        { return anuladaPor; }

    /** @return La justificación de la anulación, o {@code null} si sigue activa. */
    public String getJustificacionAnulacion() { return justificacionAnulacion; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | %s | %s",
                id, fecha, getResumenTipo(), severidad, estado, getDetalleEspecifico());
    }
}
