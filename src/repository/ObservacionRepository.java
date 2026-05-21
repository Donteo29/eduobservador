package repository;

import model.Observacion;
import java.util.List;
import java.util.Map;

/**
 * Define las operaciones que cualquier repositorio de observaciones debe cumplir.
 *
 * <p>Al igual que {@link UsuarioRepository}, esta interfaz desacopla la lógica
 * del sistema del mecanismo real de almacenamiento.</p>
 */
public interface ObservacionRepository {

    /**
     * Guarda una nueva observación o actualiza su estado si ya existe.
     *
     * @param observacion La observación a persistir.
     */
    void guardar(Observacion observacion);

    /**
     * Busca una observación por su ID único.
     *
     * @param id El ID de la observación.
     * @return La observación encontrada, o {@code null} si no existe.
     */
    Observacion buscarPorId(String id);

    /**
     * Devuelve todas las observaciones del sistema, ordenadas por fecha descendente.
     *
     * @return Lista de todas las observaciones.
     */
    List<Observacion> listar();

    /**
     * Devuelve el historial de un estudiante específico.
     *
     * @param idEstudiante El ID del estudiante.
     * @return Lista de observaciones del estudiante, vacía si no tiene ninguna.
     */
    List<Observacion> buscarPorEstudiante(String idEstudiante);

    /**
     * Devuelve cuántas observaciones activas tiene cada estudiante.
     *
     * <p>Usa una sola consulta con {@code COUNT + GROUP BY}, lo que es
     * mucho más eficiente que consultar estudiante por estudiante.</p>
     *
     * @return Mapa de ID del estudiante → total de faltas activas.
     */
    Map<String, Integer> contarPorEstudiante();
}
