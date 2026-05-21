package repository;

import model.*;
import util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación real del repositorio de observaciones usando PostgreSQL.
 *
 * <p>Las consultas de listado usan {@code JOIN} para traer todos los datos
 * necesarios en una sola llamada a la base de datos, evitando el problema
 * de las N+1 consultas.</p>
 */
public class PostgreSQLObservacionRepository implements ObservacionRepository {

    /**
     * Se necesita el repositorio de usuarios para reconstruir los objetos
     * de las observaciones cuando se busca por ID individual.
     */
    private final UsuarioRepository usuarioRepo;

    /**
     * Crea el repositorio inyectando el de usuarios.
     *
     * @param usuarioRepo Repositorio de usuarios, necesario para mapear observaciones.
     */
    public PostgreSQLObservacionRepository(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    /**
     * Guarda una nueva observación. Si ya existe una con el mismo ID,
     * solo actualiza su estado y datos de anulación (upsert).
     *
     * @param obs La observación a guardar o actualizar.
     */
    @Override
    public void guardar(Observacion obs) {
        String sql = """
            INSERT INTO observaciones (id, fecha, descripcion, severidad, estado,
                tipo, id_estudiante, id_docente, asignatura, articulo_manual,
                id_anulada_por, justificacion_anulacion)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
            ON CONFLICT (id) DO UPDATE SET
                estado=EXCLUDED.estado,
                id_anulada_por=EXCLUDED.id_anulada_por,
                justificacion_anulacion=EXCLUDED.justificacion_anulacion
            """;
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1,  obs.getId());
            ps.setDate(2,    Date.valueOf(obs.getFecha()));
            ps.setString(3,  obs.getDescripcion());
            ps.setString(4,  obs.getSeveridad().name());
            ps.setString(5,  obs.getEstado().name());
            ps.setString(6,  obs.getResumenTipo());
            ps.setString(7,  obs.getEstudiante().getId());
            ps.setString(8,  obs.getDocente().getId());
            if (obs instanceof ObservacionAcademica oa) {
                ps.setString(9,  oa.getDetalleEspecifico().replace("Asignatura: ", ""));
                ps.setNull(10, Types.VARCHAR);
            } else if (obs instanceof ObservacionDisciplinaria od) {
                ps.setNull(9, Types.VARCHAR);
                ps.setString(10, od.getDetalleEspecifico().replace("Articulo manual: ", ""));
            }
            ps.setString(11, obs.getAnuladaPor() != null ? obs.getAnuladaPor().getId() : null);
            ps.setString(12, obs.getJustificacionAnulacion());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error guardando observación: " + ex.getMessage(), ex);
        }
    }

    /**
     * Busca una observación por su ID. Hace consultas adicionales al repositorio
     * de usuarios para reconstruir el estudiante, docente y coordinador.
     *
     * @param id El ID de la observación.
     * @return La observación encontrada, o {@code null} si no existe.
     */
    @Override
    public Observacion buscarPorId(String id) {
        String sql = "SELECT * FROM observaciones WHERE id = ?";
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException ex) {
            throw new RuntimeException("Error buscando observación: " + ex.getMessage(), ex);
        }
        return null;
    }

    /**
     * Devuelve todas las observaciones del sistema ordenadas por fecha descendente.
     * Usa un {@code JOIN} para evitar consultas adicionales por cada observación.
     *
     * @return Lista de todas las observaciones.
     */
    @Override
    public List<Observacion> listar() {
        List<Observacion> lista = new ArrayList<>();
        String sql = """
            SELECT
                o.id, o.fecha, o.descripcion, o.severidad, o.estado,
                o.tipo, o.asignatura, o.articulo_manual,
                o.justificacion_anulacion,
                u_est.id                 AS est_id,
                u_est.nombre             AS est_nombre,
                u_est.correo             AS est_correo,
                u_est.grado              AS est_grado,
                u_est.codigo_estudiantil AS est_codigo,
                u_doc.id                 AS doc_id,
                u_doc.nombre             AS doc_nombre,
                u_doc.correo             AS doc_correo,
                u_doc.area               AS doc_area,
                u_coo.id                 AS coo_id,
                u_coo.nombre             AS coo_nombre,
                u_coo.correo             AS coo_correo,
                u_coo.dependencia        AS coo_dependencia
            FROM observaciones o
            JOIN usuarios u_est ON u_est.id = o.id_estudiante
            JOIN usuarios u_doc ON u_doc.id = o.id_docente
            LEFT JOIN usuarios u_coo ON u_coo.id = o.id_anulada_por
            ORDER BY o.fecha DESC
            """;
        try (Connection c = ConexionDB.obtener();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearConJoin(rs));
        } catch (SQLException ex) {
            throw new RuntimeException("Error listando observaciones: " + ex.getMessage(), ex);
        }
        return lista;
    }

    /**
     * Devuelve todas las observaciones de un estudiante, ordenadas por fecha descendente.
     * También usa {@code JOIN} para obtener todo en una sola consulta.
     *
     * @param idEstudiante El ID del estudiante.
     * @return Lista de observaciones del estudiante.
     */
    @Override
    public List<Observacion> buscarPorEstudiante(String idEstudiante) {
        List<Observacion> lista = new ArrayList<>();
        String sql = """
            SELECT
                o.id, o.fecha, o.descripcion, o.severidad, o.estado,
                o.tipo, o.asignatura, o.articulo_manual,
                o.justificacion_anulacion,
                u_est.id                 AS est_id,
                u_est.nombre             AS est_nombre,
                u_est.correo             AS est_correo,
                u_est.grado              AS est_grado,
                u_est.codigo_estudiantil AS est_codigo,
                u_doc.id                 AS doc_id,
                u_doc.nombre             AS doc_nombre,
                u_doc.correo             AS doc_correo,
                u_doc.area               AS doc_area,
                u_coo.id                 AS coo_id,
                u_coo.nombre             AS coo_nombre,
                u_coo.correo             AS coo_correo,
                u_coo.dependencia        AS coo_dependencia
            FROM observaciones o
            JOIN usuarios u_est ON u_est.id = o.id_estudiante
            JOIN usuarios u_doc ON u_doc.id = o.id_docente
            LEFT JOIN usuarios u_coo ON u_coo.id = o.id_anulada_por
            WHERE o.id_estudiante = ?
            ORDER BY o.fecha DESC
            """;
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idEstudiante);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapearConJoin(rs));
        } catch (SQLException ex) {
            throw new RuntimeException("Error buscando observaciones: " + ex.getMessage(), ex);
        }
        return lista;
    }

    /**
     * Cuenta cuántas observaciones activas tiene cada estudiante en una sola consulta.
     *
     * @return Mapa de ID del estudiante → número de faltas activas.
     */
    @Override
    public Map<String, Integer> contarPorEstudiante() {
        Map<String, Integer> conteo = new HashMap<>();
        String sql = """
            SELECT id_estudiante, COUNT(*) AS total
            FROM observaciones
            WHERE estado <> 'ANULADA'
            GROUP BY id_estudiante
            """;
        try (Connection c = ConexionDB.obtener();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                conteo.put(rs.getString("id_estudiante"), rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error contando observaciones: " + ex.getMessage(), ex);
        }
        return conteo;
    }

    /**
     * Convierte una fila del ResultSet (con JOIN) en el objeto Observacion correspondiente.
     * Si la observación está anulada, también reconstruye el coordinador que la anuló.
     *
     * @param rs Fila actual con todos los campos del JOIN.
     * @return La observación construida.
     * @throws SQLException          Si falla la lectura de algún campo.
     * @throws IllegalStateException Si el tipo de observación no es reconocido.
     */
    private Observacion mapearConJoin(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        Severidad sev = Severidad.valueOf(rs.getString("severidad"));
        EstadoObservacion estado = EstadoObservacion.valueOf(rs.getString("estado"));

        Estudiante est = new Estudiante(
                rs.getString("est_id"),
                rs.getString("est_nombre"),
                rs.getString("est_correo"),
                rs.getString("est_grado"),
                rs.getString("est_codigo")
        );

        Docente doc = new Docente(
                rs.getString("doc_id"),
                rs.getString("doc_nombre"),
                rs.getString("doc_correo"),
                rs.getString("doc_area")
        );

        Observacion obs = switch (tipo) {
            case "ACADEMICA"     -> new ObservacionAcademica(
                    rs.getString("id"),
                    rs.getDate("fecha").toLocalDate(),
                    rs.getString("descripcion"),
                    sev, est, doc,
                    rs.getString("asignatura"));
            case "DISCIPLINARIA" -> new ObservacionDisciplinaria(
                    rs.getString("id"),
                    rs.getDate("fecha").toLocalDate(),
                    rs.getString("descripcion"),
                    sev, est, doc,
                    rs.getString("articulo_manual"));
            default -> throw new IllegalStateException("Tipo desconocido: " + tipo);
        };

        if (estado == EstadoObservacion.ANULADA) {
            String cooId = rs.getString("coo_id");
            if (cooId != null) {
                Coordinador coord = new Coordinador(
                        cooId,
                        rs.getString("coo_nombre"),
                        rs.getString("coo_correo"),
                        rs.getString("coo_dependencia")
                );
                obs.anular(coord, rs.getString("justificacion_anulacion"));
            }
        }
        return obs;
    }

    /**
     * Convierte una fila simple del ResultSet en una Observacion,
     * consultando al repositorio de usuarios para obtener los objetos relacionados.
     * Se usa solo en {@link #buscarPorId(String)}.
     *
     * @param rs Fila actual del ResultSet.
     * @return La observación construida.
     * @throws SQLException          Si falla la lectura de algún campo.
     * @throws IllegalStateException Si el tipo no es reconocido.
     */
    private Observacion mapear(ResultSet rs) throws SQLException {
        String tipo            = rs.getString("tipo");
        Estudiante est         = (Estudiante)  usuarioRepo.buscarPorId(rs.getString("id_estudiante"));
        Docente doc            = (Docente)     usuarioRepo.buscarPorId(rs.getString("id_docente"));
        Severidad sev          = Severidad.valueOf(rs.getString("severidad"));
        EstadoObservacion estado = EstadoObservacion.valueOf(rs.getString("estado"));

        Observacion obs = switch (tipo) {
            case "ACADEMICA"     -> new ObservacionAcademica(
                    rs.getString("id"),
                    rs.getDate("fecha").toLocalDate(),
                    rs.getString("descripcion"),
                    sev, est, doc,
                    rs.getString("asignatura"));
            case "DISCIPLINARIA" -> new ObservacionDisciplinaria(
                    rs.getString("id"),
                    rs.getDate("fecha").toLocalDate(),
                    rs.getString("descripcion"),
                    sev, est, doc,
                    rs.getString("articulo_manual"));
            default -> throw new IllegalStateException("Tipo desconocido: " + tipo);
        };

        if (estado == EstadoObservacion.ANULADA) {
            String idCoord = rs.getString("id_anulada_por");
            if (idCoord != null) {
                Coordinador coord = (Coordinador) usuarioRepo.buscarPorId(idCoord);
                obs.anular(coord, rs.getString("justificacion_anulacion"));
            }
        }
        return obs;
    }
}
