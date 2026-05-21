
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para el modelo de observaciones de EduObservador.
 *
 * <p>Aquí verificamos que las clases {@link ObservacionAcademica} y
 * {@link ObservacionDisciplinaria} se comporten exactamente como esperamos:
 * que se creen bien con datos válidos, que rechacen datos incorrectos
 * (lanzando excepciones), y que métodos como {@code anular()} funcionen
 * correctamente.</p>
 *
 * <p>También probamos el {@link ReporteGeneral} para asegurarnos de que
 * sus contadores devuelvan los valores correctos.</p>
 *
 * <p>Antes de cada prueba se crean tres usuarios de ejemplo (estudiante,
 * docente y coordinador) que se reutilizan en todos los tests.</p>
 *
 * @author EduObservador
 * @version 4.0
 */
@DisplayName("Pruebas del modelo Observacion")
class ObservacionTest {

    private Estudiante estudiante;
    private Docente docente;
    private Coordinador coordinador;

    /**
     * Se ejecuta antes de cada prueba para preparar los objetos de ejemplo.
     *
     * <p>Crea un estudiante, un docente y un coordinador con datos ficticios
     * listos para usarse en los tests que los necesiten.</p>
     */
    @BeforeEach
    void setUp() {
        estudiante  = new Estudiante("E001", "Juan Pérez", "juan@edu.co", "10A", "2024001");
        docente     = new Docente("D001", "Prof. García", "garcia@edu.co", "Matemáticas");
        coordinador = new Coordinador("C001", "Coord. Ramos", "ramos@edu.co", "Rectoría");
    }

    // ─────────────────────────────────────────
    // ObservacionAcademica – creación válida
    // ─────────────────────────────────────────

    /**
     * Verifica que una observación académica se crea correctamente cuando
     * se proporcionan todos los datos en orden.
     * Comprueba que el id, fecha, descripción, severidad, estudiante, docente
     * y estado inicial sean exactamente los que se pasaron al constructor.
     */
    @Test
    @DisplayName("ObservacionAcademica: se crea correctamente con datos válidos")
    void academicaCreadaConDatosValidos() {
        ObservacionAcademica obs = new ObservacionAcademica(
                "OBS001", LocalDate.of(2024, 3, 15),
                "Falta de tareas", Severidad.LEVE,
                estudiante, docente, "Matemáticas");

        assertEquals("OBS001",         obs.getId());
        assertEquals(LocalDate.of(2024, 3, 15), obs.getFecha());
        assertEquals("Falta de tareas", obs.getDescripcion());
        assertEquals(Severidad.LEVE,    obs.getSeveridad());
        assertEquals(estudiante,        obs.getEstudiante());
        assertEquals(docente,           obs.getDocente());
        assertEquals(EstadoObservacion.ACTIVA, obs.getEstado());
        assertNull(obs.getAnuladaPor());
        assertNull(obs.getJustificacionAnulacion());
    }

    /**
     * Verifica que {@code getResumenTipo()} devuelve el texto {@code "ACADEMICA"}
     * para identificar correctamente el tipo de observación.
     */
    @Test
    @DisplayName("ObservacionAcademica: getResumenTipo retorna ACADEMICA")
    void academicaGetResumenTipo() {
        ObservacionAcademica obs = crearAcademica("OBS002", "Descripcion", "Lengua");
        assertEquals("ACADEMICA", obs.getResumenTipo());
    }

    /**
     * Verifica que {@code getDetalleEspecifico()} incluye el nombre de la asignatura
     * en su texto, para que al mostrar el detalle se pueda saber a qué materia corresponde.
     */
    @Test
    @DisplayName("ObservacionAcademica: getDetalleEspecifico contiene la asignatura")
    void academicaGetDetalleEspecifico() {
        ObservacionAcademica obs = crearAcademica("OBS003", "Desc", "Ciencias Naturales");
        assertTrue(obs.getDetalleEspecifico().contains("Ciencias Naturales"));
    }

    /**
     * Verifica que el {@code toString()} de una observación académica incluye
     * el id, el tipo y la severidad, que son los datos más importantes al
     * imprimir o registrar la observación en logs.
     */
    @Test
    @DisplayName("ObservacionAcademica: toString contiene id, tipo y severidad")
    void academicaToStringContieneInfo() {
        ObservacionAcademica obs = crearAcademica("OBS004", "Desc", "Historia");
        String str = obs.toString();
        assertTrue(str.contains("OBS004"));
        assertTrue(str.contains("ACADEMICA"));
        assertTrue(str.contains("LEVE"));
    }

    // ─────────────────────────────────────────
    // ObservacionAcademica – validaciones
    // ─────────────────────────────────────────

    /**
     * Confirma que el sistema no permite crear una observación académica
     * sin asignatura: debe lanzar {@link IllegalArgumentException}.
     */
    @Test
    @DisplayName("ObservacionAcademica: lanza excepción si asignatura es null")
    void academicaAsignaturaNullLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                new ObservacionAcademica("OBS-ERR", LocalDate.now(),
                        "Desc", Severidad.LEVE, estudiante, docente, null));
    }

    /**
     * Confirma que pasar una asignatura en blanco (solo espacios) también
     * lanza {@link IllegalArgumentException}, ya que no es un valor válido.
     */
    @Test
    @DisplayName("ObservacionAcademica: lanza excepción si asignatura está vacía")
    void academicaAsignaturaVaciaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                new ObservacionAcademica("OBS-ERR", LocalDate.now(),
                        "Desc", Severidad.LEVE, estudiante, docente, "   "));
    }

    /**
     * Confirma que no se puede crear una observación sin descripción:
     * debe lanzar {@link NullPointerException}.
     */
    @Test
    @DisplayName("ObservacionAcademica: lanza excepción si descripcion es null")
    void academicaDescripcionNullLanzaExcepcion() {
        assertThrows(NullPointerException.class, () ->
                new ObservacionAcademica("OBS-ERR", LocalDate.now(),
                        null, Severidad.LEVE, estudiante, docente, "Mate"));
    }

    /**
     * Confirma que una descripción compuesta solo de espacios en blanco
     * no es aceptada y lanza {@link IllegalArgumentException}.
     */
    @Test
    @DisplayName("ObservacionAcademica: lanza excepción si descripcion está en blanco")
    void academicaDescripcionBlancoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                new ObservacionAcademica("OBS-ERR", LocalDate.now(),
                        "   ", Severidad.LEVE, estudiante, docente, "Mate"));
    }

    /**
     * Confirma que no se puede crear una observación sin fecha:
     * debe lanzar {@link NullPointerException}.
     */
    @Test
    @DisplayName("ObservacionAcademica: lanza excepción si fecha es null")
    void academicaFechaNullLanzaExcepcion() {
        assertThrows(NullPointerException.class, () ->
                new ObservacionAcademica("OBS-ERR", null,
                        "Desc", Severidad.LEVE, estudiante, docente, "Mate"));
    }

    // ─────────────────────────────────────────
    // ObservacionDisciplinaria – creación válida
    // ─────────────────────────────────────────

    /**
     * Verifica que una observación disciplinaria se crea bien con datos completos
     * y que el estado inicial sea {@link EstadoObservacion#ACTIVA}.
     */
    @Test
    @DisplayName("ObservacionDisciplinaria: se crea correctamente con datos válidos")
    void disciplinariaCreadaConDatosValidos() {
        ObservacionDisciplinaria obs = new ObservacionDisciplinaria(
                "OBS101", LocalDate.of(2024, 4, 1),
                "Pelea en clase", Severidad.GRAVE,
                estudiante, docente, "Art. 35");

        assertEquals("OBS101",       obs.getId());
        assertEquals(Severidad.GRAVE, obs.getSeveridad());
        assertEquals(EstadoObservacion.ACTIVA, obs.getEstado());
    }

    /**
     * Verifica que {@code getResumenTipo()} devuelve {@code "DISCIPLINARIA"}
     * para una observación de este tipo.
     */
    @Test
    @DisplayName("ObservacionDisciplinaria: getResumenTipo retorna DISCIPLINARIA")
    void disciplinariaGetResumenTipo() {
        ObservacionDisciplinaria obs = crearDisciplinaria("OBS102", "Desc", "Art. 10");
        assertEquals("DISCIPLINARIA", obs.getResumenTipo());
    }

    /**
     * Verifica que {@code getDetalleEspecifico()} menciona el artículo del manual
     * de convivencia aplicado, para que quede trazabilidad de la norma infringida.
     */
    @Test
    @DisplayName("ObservacionDisciplinaria: getDetalleEspecifico contiene el artículo")
    void disciplinariaGetDetalleEspecifico() {
        ObservacionDisciplinaria obs = crearDisciplinaria("OBS103", "Desc", "Art. 22");
        assertTrue(obs.getDetalleEspecifico().contains("Art. 22"));
    }

    /**
     * Confirma que no se puede crear una observación disciplinaria sin
     * artículo del manual de convivencia (null): lanza {@link IllegalArgumentException}.
     */
    @Test
    @DisplayName("ObservacionDisciplinaria: lanza excepción si articuloManual es null")
    void disciplinariaArticuloNullLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                new ObservacionDisciplinaria("OBS-ERR", LocalDate.now(),
                        "Desc", Severidad.GRAVE, estudiante, docente, null));
    }

    /**
     * Confirma que pasar una cadena vacía como artículo del manual también
     * lanza {@link IllegalArgumentException}.
     */
    @Test
    @DisplayName("ObservacionDisciplinaria: lanza excepción si articuloManual está vacío")
    void disciplinariaArticuloVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                new ObservacionDisciplinaria("OBS-ERR", LocalDate.now(),
                        "Desc", Severidad.GRAVE, estudiante, docente, ""));
    }

    // ─────────────────────────────────────────
    // Severidades
    // ─────────────────────────────────────────

    /**
     * Verifica que se puede asignar severidad {@link Severidad#GRAVE}
     * a una observación académica y que se guarda correctamente.
     */
    @Test
    @DisplayName("Severidad GRAVE se asigna correctamente")
    void severidadGraveAsignadaCorrectamente() {
        ObservacionAcademica obs = new ObservacionAcademica(
                "OBS-G", LocalDate.now(), "Desc", Severidad.GRAVE,
                estudiante, docente, "Física");
        assertEquals(Severidad.GRAVE, obs.getSeveridad());
    }

    /**
     * Verifica que se puede asignar severidad {@link Severidad#GRAVISIMA}
     * a una observación disciplinaria y que se guarda correctamente.
     */
    @Test
    @DisplayName("Severidad GRAVISIMA se asigna correctamente")
    void severidadGravisimaAsignadaCorrectamente() {
        ObservacionDisciplinaria obs = new ObservacionDisciplinaria(
                "OBS-GG", LocalDate.now(), "Desc", Severidad.GRAVISIMA,
                estudiante, docente, "Art. 50");
        assertEquals(Severidad.GRAVISIMA, obs.getSeveridad());
    }

    // ─────────────────────────────────────────
    // Método anular()
    // ─────────────────────────────────────────

    /**
     * Verifica que al anular una observación el estado pasa a
     * {@link EstadoObservacion#ANULADA} y queda registrado quién la anuló
     * y por qué.
     */
    @Test
    @DisplayName("anular: cambia estado a ANULADA y registra coordinador y justificación")
    void anularObservacionCambiaEstado() {
        ObservacionAcademica obs = crearAcademica("OBS-A1", "Desc", "Arte");

        obs.anular(coordinador, "Error de registro");

        assertEquals(EstadoObservacion.ANULADA, obs.getEstado());
        assertEquals(coordinador,              obs.getAnuladaPor());
        assertEquals("Error de registro",      obs.getJustificacionAnulacion());
    }

    /**
     * Verifica que intentar anular con {@code coordinador = null} lanza
     * {@link IllegalArgumentException}, porque siempre debe saber quién anuló.
     */
    @Test
    @DisplayName("anular: lanza excepción si coordinador es null")
    void anularConCoordinadorNullLanzaExcepcion() {
        ObservacionAcademica obs = crearAcademica("OBS-A2", "Desc", "Música");
        assertThrows(IllegalArgumentException.class, () ->
                obs.anular(null, "Justificación válida"));
    }

    /**
     * Verifica que intentar anular sin justificación ({@code null}) lanza
     * {@link IllegalArgumentException}, porque la razón de la anulación es obligatoria.
     */
    @Test
    @DisplayName("anular: lanza excepción si justificación es null")
    void anularConJustificacionNullLanzaExcepcion() {
        ObservacionAcademica obs = crearAcademica("OBS-A3", "Desc", "Ed. Física");
        assertThrows(IllegalArgumentException.class, () ->
                obs.anular(coordinador, null));
    }

    /**
     * Verifica que pasar una justificación en blanco (solo espacios) tampoco
     * se acepta: debe lanzar {@link IllegalArgumentException}.
     */
    @Test
    @DisplayName("anular: lanza excepción si justificación está en blanco")
    void anularConJustificacionBlancoLanzaExcepcion() {
        ObservacionAcademica obs = crearAcademica("OBS-A4", "Desc", "Filosofía");
        assertThrows(IllegalArgumentException.class, () ->
                obs.anular(coordinador, "   "));
    }

    // ─────────────────────────────────────────
    // ReporteGeneral
    // ─────────────────────────────────────────

    /**
     * Verifica que todos los getters de {@link ReporteGeneral} devuelven
     * exactamente los valores que se le pasaron al constructor.
     */
    @Test
    @DisplayName("ReporteGeneral: getters retornan los valores correctos")
    void reporteGeneralGetters() {
        ReporteGeneral r = new ReporteGeneral(10, 7, 3, 4, 6);
        assertEquals(10, r.getTotal());
        assertEquals(7,  r.getActivas());
        assertEquals(3,  r.getAnuladas());
        assertEquals(4,  r.getAcademicas());
        assertEquals(6,  r.getDisciplinarias());
    }

    /**
     * Verifica que un reporte con todos los contadores en cero es válido
     * (no lanza ningún error ni excepción).
     */
    @Test
    @DisplayName("ReporteGeneral: total cero es válido")
    void reporteGeneralConCero() {
        ReporteGeneral r = new ReporteGeneral(0, 0, 0, 0, 0);
        assertEquals(0, r.getTotal());
    }

    // ─────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────

    /**
     * Crea una {@link ObservacionAcademica} de prueba con severidad LEVE.
     * Sirve para no repetir el constructor completo en cada test.
     *
     * @param id         identificador de la observación
     * @param desc       descripción del incidente
     * @param asignatura nombre de la materia involucrada
     * @return la observación académica lista para usar en el test
     */
    private ObservacionAcademica crearAcademica(String id, String desc, String asignatura) {
        return new ObservacionAcademica(id, LocalDate.now(), desc,
                Severidad.LEVE, estudiante, docente, asignatura);
    }

    /**
     * Crea una {@link ObservacionDisciplinaria} de prueba con severidad GRAVE.
     * Sirve para no repetir el constructor completo en cada test.
     *
     * @param id       identificador de la observación
     * @param desc     descripción del incidente
     * @param articulo artículo del manual de convivencia aplicado
     * @return la observación disciplinaria lista para usar en el test
     */
    private ObservacionDisciplinaria crearDisciplinaria(String id, String desc, String articulo) {
        return new ObservacionDisciplinaria(id, LocalDate.now(), desc,
                Severidad.GRAVE, estudiante, docente, articulo);
    }
}
