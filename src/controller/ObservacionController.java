package controller;

import model.Coordinador;
import model.Docente;
import model.Estudiante;
import model.Observacion;
import model.ObservacionAcademica;
import model.ObservacionDisciplinaria;
import model.ReporteGeneral;
import model.Severidad;
import service.ObservacionService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Recibe las acciones del usuario desde la vista y las delega al servicio de observaciones.
 *
 * <p>No tiene lógica de negocio propia. Su trabajo es construir el objeto
 * de observación con los datos que llegan desde la vista y pasárselo al servicio.</p>
 */
public class ObservacionController {

    private final ObservacionService observacionService;

    /**
     * Crea el controlador inyectando el servicio de observaciones.
     *
     * @param observacionService El servicio que manejará la lógica.
     */
    public ObservacionController(ObservacionService observacionService) {
        this.observacionService = observacionService;
    }

    /**
     * Registra una nueva observación académica.
     *
     * @param id          ID único para la observación.
     * @param fecha       Fecha del evento.
     * @param descripcion Descripción de lo ocurrido.
     * @param severidad   Nivel de gravedad.
     * @param estudiante  Estudiante involucrado.
     * @param docente     Docente que la registra.
     * @param asignatura  Asignatura relacionada.
     */
    public void registrarObservacionAcademica(String id, LocalDate fecha, String descripcion,
                                              Severidad severidad, Estudiante estudiante,
                                              Docente docente, String asignatura) {
        observacionService.registrarObservacion(
                new ObservacionAcademica(id, fecha, descripcion, severidad, estudiante, docente, asignatura));
    }

    /**
     * Registra una nueva observación disciplinaria.
     *
     * @param id             ID único para la observación.
     * @param fecha          Fecha del evento.
     * @param descripcion    Descripción de lo ocurrido.
     * @param severidad      Nivel de gravedad.
     * @param estudiante     Estudiante involucrado.
     * @param docente        Docente que la registra.
     * @param articulo       Artículo del manual de convivencia infringido.
     */
    public void registrarObservacionDisciplinaria(String id, LocalDate fecha, String descripcion,
                                                  Severidad severidad, Estudiante estudiante,
                                                  Docente docente, String articulo) {
        observacionService.registrarObservacion(
                new ObservacionDisciplinaria(id, fecha, descripcion, severidad, estudiante, docente, articulo));
    }

    /**
     * Devuelve el historial de observaciones de un estudiante.
     *
     * @param idEstudiante El ID del estudiante.
     * @return Lista de sus observaciones, de la más reciente a la más antigua.
     */
    public List<Observacion> consultarHistorialEstudiante(String idEstudiante) {
        return observacionService.consultarHistorialEstudiante(idEstudiante);
    }

    /**
     * Devuelve cuántas faltas activas tiene cada estudiante en una sola consulta.
     * Útil para poblar listas de estudiantes sin hacer una consulta por cada uno.
     *
     * @return Mapa de ID del estudiante → número de faltas activas.
     */
    public Map<String, Integer> contarFaltasPorEstudiante() {
        return observacionService.contarFaltasPorEstudiante();
    }

    /**
     * @deprecated Usar {@link #consultarHistorialEstudiante(String)} en su lugar.
     *
     * @param idEstudiante El ID del estudiante.
     * @return Lista de observaciones del estudiante.
     */
    @Deprecated
    public List<Observacion> consultarHistorial(String idEstudiante) {
        return consultarHistorialEstudiante(idEstudiante);
    }

    /**
     * Devuelve todas las observaciones del sistema.
     * Se usa principalmente desde la vista de reportes del coordinador.
     *
     * @return Lista de todas las observaciones.
     */
    public List<Observacion> listarObservaciones() {
        return observacionService.listarTodasLasObservaciones();
    }

    /**
     * Anula una observación existente.
     *
     * @param idObservacion ID de la observación a anular.
     * @param coordinador   El coordinador que autoriza la anulación.
     * @param justificacion La razón por la que se anula.
     */
    public void anularObservacion(String idObservacion, Coordinador coordinador, String justificacion) {
        observacionService.anularObservacion(idObservacion, coordinador, justificacion);
    }

    /**
     * Genera y devuelve el reporte general del sistema con los conteos estadísticos.
     *
     * @return Un {@link ReporteGeneral} con todos los totales calculados.
     */
    public ReporteGeneral obtenerReporte() {
        return observacionService.generarReporteGeneral();
    }
}
