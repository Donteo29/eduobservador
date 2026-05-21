package service;

import model.Coordinador;
import model.EstadoObservacion;
import model.Observacion;
import model.ReporteGeneral;
import repository.ObservacionRepository;

import java.util.List;
import java.util.Map;

/**
 * Contiene la lógica de negocio relacionada con las observaciones.
 *
 * <p>Al igual que {@link UsuarioService}, esta clase no conoce
 * la interfaz ni la base de datos. Solo aplica reglas: validar que
 * la observación exista antes de anularla, calcular estadísticas, etc.</p>
 */
public class ObservacionService {

    private final ObservacionRepository observacionRepository;

    /**
     * Crea el servicio inyectando el repositorio de observaciones.
     *
     * @param observacionRepository El repositorio a usar.
     */
    public ObservacionService(ObservacionRepository observacionRepository) {
        this.observacionRepository = observacionRepository;
    }

    /**
     * Guarda una nueva observación en el sistema.
     *
     * @param observacion La observación ya construida y validada.
     */
    public void registrarObservacion(Observacion observacion) {
        observacionRepository.guardar(observacion);
    }

    /**
     * Devuelve el historial de observaciones de un estudiante,
     * ordenado de la más reciente a la más antigua.
     *
     * @param idEstudiante El ID del estudiante.
     * @return Lista de sus observaciones, vacía si no tiene ninguna.
     */
    public List<Observacion> consultarHistorialEstudiante(String idEstudiante) {
        return observacionRepository.buscarPorEstudiante(idEstudiante);
    }

    /**
     * Devuelve cuántas faltas activas tiene cada estudiante, en una sola consulta.
     * Es más eficiente que llamar a {@link #consultarHistorialEstudiante} para cada uno.
     *
     * @return Mapa de ID del estudiante → número de faltas activas.
     */
    public Map<String, Integer> contarFaltasPorEstudiante() {
        return observacionRepository.contarPorEstudiante();
    }

    /**
     * Devuelve todas las observaciones del sistema.
     * Se usa principalmente para generar el reporte general.
     *
     * @return Lista de todas las observaciones.
     */
    public List<Observacion> listarTodasLasObservaciones() {
        return observacionRepository.listar();
    }

    /**
     * Anula una observación existente. Si no se encuentra la observación,
     * lanza una excepción antes de intentar anularla.
     *
     * @param idObservacion ID de la observación a anular.
     * @param coordinador   El coordinador que autoriza la anulación.
     * @param justificacion La razón de la anulación.
     * @throws IllegalArgumentException si la observación no existe.
     */
    public void anularObservacion(String idObservacion, Coordinador coordinador, String justificacion) {
        Observacion observacion = observacionRepository.buscarPorId(idObservacion);
        if (observacion == null) {
            throw new IllegalArgumentException("Observacion no encontrada: " + idObservacion);
        }
        observacion.anular(coordinador, justificacion);
    }

    /**
     * Genera un resumen estadístico de todas las observaciones del sistema.
     * Los conteos se calculan en el momento de la llamada.
     *
     * @return Un objeto {@link ReporteGeneral} con los totales calculados.
     */
    public ReporteGeneral generarReporteGeneral() {
        List<Observacion> todas = observacionRepository.listar();
        long activas        = todas.stream().filter(o -> o.getEstado() == EstadoObservacion.ACTIVA).count();
        long anuladas       = todas.size() - activas;
        long academicas     = todas.stream().filter(o -> o.getResumenTipo().equals("ACADEMICA")).count();
        long disciplinarias = todas.stream().filter(o -> o.getResumenTipo().equals("DISCIPLINARIA")).count();
        return new ReporteGeneral(todas.size(), activas, anuladas, academicas, disciplinarias);
    }
}
