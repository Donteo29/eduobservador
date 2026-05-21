package repository;

import model.*;
import util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación real del repositorio de usuarios usando PostgreSQL.
 *
 * <p>Cada método abre su propia conexión a la base de datos, ejecuta
 * la consulta y la cierra al terminar. Si algo falla, lanza una
 * {@link RuntimeException} con el detalle del error.</p>
 */
public class PostgreSQLUsuarioRepository implements UsuarioRepository {

    /**
     * Guarda un usuario nuevo con la contraseña por defecto {@code "1234"}.
     * Si ya existe un usuario con ese ID, actualiza sus datos.
     *
     * @param usuario El usuario a guardar.
     */
    @Override
    public void guardar(Usuario usuario) {
        guardarConClave(usuario, "1234");
    }

    /**
     * Guarda un usuario nuevo con una contraseña personalizada.
     * Si el ID ya existe, actualiza todos los campos (upsert).
     *
     * @param usuario    El usuario a guardar.
     * @param contrasena La contraseña que se le asignará.
     */
    @Override
    public void guardarConClave(Usuario usuario, String contrasena) {
        String sql = """
            INSERT INTO usuarios (id, nombre, correo, rol, activo,
                                  grado, codigo_estudiantil, area, dependencia, contrasena)
            VALUES (?,?,?,?,?,?,?,?,?,?)
            ON CONFLICT (id) DO UPDATE SET
                nombre=EXCLUDED.nombre, correo=EXCLUDED.correo,
                activo=EXCLUDED.activo, grado=EXCLUDED.grado,
                codigo_estudiantil=EXCLUDED.codigo_estudiantil,
                area=EXCLUDED.area, dependencia=EXCLUDED.dependencia,
                contrasena=EXCLUDED.contrasena
            """;
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, usuario.getId());
            ps.setString(2, usuario.getNombreCompleto());
            ps.setString(3, usuario.getCorreo());
            ps.setString(4, usuario.getRol());
            ps.setBoolean(5, usuario.isActivo());
            if (usuario instanceof Estudiante e) {
                ps.setString(6, e.getGrado());
                ps.setString(7, e.getCodigoEstudiantil());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            } else if (usuario instanceof Docente d) {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setString(8, d.getArea());
                ps.setNull(9, Types.VARCHAR);
            } else if (usuario instanceof Coordinador co) {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, co.getDependencia());
            }
            ps.setString(10, contrasena != null && !contrasena.isBlank() ? contrasena : "1234");
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error guardando usuario: " + ex.getMessage(), ex);
        }
    }

    /**
     * Busca un usuario por su ID.
     *
     * @param id El ID o documento del usuario.
     * @return El usuario encontrado, o {@code null} si no existe.
     */
    @Override
    public Usuario buscarPorId(String id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException ex) {
            throw new RuntimeException("Error buscando usuario: " + ex.getMessage(), ex);
        }
        return null;
    }

    /**
     * Busca un usuario por su ID y contraseña. Se usa exclusivamente para
     * validar el inicio de sesión. Solo devuelve usuarios activos.
     *
     * @param id         ID o documento del usuario.
     * @param contrasena Contraseña ingresada.
     * @return El usuario si las credenciales son correctas, {@code null} si no.
     */
    public Usuario buscarPorIdYContrasena(String id, String contrasena) {
        String sql = "SELECT * FROM usuarios WHERE id = ? AND contrasena = ? AND activo = TRUE";
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, contrasena);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException ex) {
            throw new RuntimeException("Error en login: " + ex.getMessage(), ex);
        }
        return null;
    }

    /**
     * Actualiza los datos de un usuario sin cambiar su contraseña.
     *
     * @param usuario El usuario con los datos actualizados.
     */
    @Override
    public void actualizar(model.Usuario usuario) {
        actualizarConClave(usuario, null);
    }

    /**
     * Actualiza los datos de un usuario y, si se pasa una contraseña nueva,
     * también la cambia. Si {@code nuevaContrasena} es nula o vacía, se ignora.
     *
     * @param usuario         El usuario con los datos actualizados.
     * @param nuevaContrasena La nueva contraseña, o {@code null} para no cambiarla.
     */
    @Override
    public void actualizarConClave(model.Usuario usuario, String nuevaContrasena) {
        String sql = nuevaContrasena != null && !nuevaContrasena.isBlank()
                ? """
            UPDATE usuarios
               SET nombre               = ?,
                   correo               = ?,
                   grado                = ?,
                   codigo_estudiantil   = ?,
                   area                 = ?,
                   dependencia          = ?,
                   contrasena           = ?
             WHERE id = ?
            """
                : """
            UPDATE usuarios
               SET nombre               = ?,
                   correo               = ?,
                   grado                = ?,
                   codigo_estudiantil   = ?,
                   area                 = ?,
                   dependencia          = ?
             WHERE id = ?
            """;
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombreCompleto());
            ps.setString(2, usuario.getCorreo());
            if (usuario instanceof model.Estudiante e) {
                ps.setString(3, e.getGrado());
                ps.setString(4, e.getCodigoEstudiantil());
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
            } else if (usuario instanceof model.Docente d) {
                ps.setNull(3, Types.VARCHAR);
                ps.setNull(4, Types.VARCHAR);
                ps.setString(5, d.getArea());
                ps.setNull(6, Types.VARCHAR);
            } else if (usuario instanceof model.Coordinador co) {
                ps.setNull(3, Types.VARCHAR);
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.VARCHAR);
                ps.setString(6, co.getDependencia());
            } else {
                ps.setNull(3, Types.VARCHAR);
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
            }
            if (nuevaContrasena != null && !nuevaContrasena.isBlank()) {
                ps.setString(7, nuevaContrasena.trim());
                ps.setString(8, usuario.getId());
            } else {
                ps.setString(7, usuario.getId());
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error actualizando usuario: " + ex.getMessage(), ex);
        }
    }

    /**
     * Marca al usuario como inactivo en la base de datos.
     * No lo elimina; solo pone {@code activo = false}.
     *
     * @param id El ID del usuario a deshabilitar.
     */
    @Override
    public void deshabilitar(String id) {
        String sql = "UPDATE usuarios SET activo = FALSE WHERE id = ?";
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error deshabilitando usuario: " + ex.getMessage(), ex);
        }
    }

    /**
     * Reactiva un usuario que estaba deshabilitado, poniendo {@code activo = true}.
     *
     * @param id El ID del usuario a habilitar.
     */
    @Override
    public void habilitar(String id) {
        String sql = "UPDATE usuarios SET activo = TRUE WHERE id = ?";
        try (Connection c = ConexionDB.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error habilitando usuario: " + ex.getMessage(), ex);
        }
    }

    /**
     * Devuelve todos los usuarios ordenados por rol y nombre.
     *
     * @return Lista de todos los usuarios del sistema.
     */
    @Override
    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY rol, nombre";
        try (Connection c = ConexionDB.obtener();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            throw new RuntimeException("Error listando usuarios: " + ex.getMessage(), ex);
        }
        return lista;
    }

    /**
     * Convierte una fila del ResultSet en el objeto Java correspondiente
     * (Estudiante, Docente o Coordinador) según el campo {@code rol}.
     *
     * @param rs Fila actual del ResultSet.
     * @return El objeto de usuario construido.
     * @throws SQLException            Si falla la lectura de algún campo.
     * @throws IllegalStateException   Si el rol no es reconocido.
     */
    private Usuario mapear(ResultSet rs) throws SQLException {
        String id      = rs.getString("id");
        String nombre  = rs.getString("nombre");
        String correo  = rs.getString("correo");
        String rol     = rs.getString("rol");
        boolean activo = rs.getBoolean("activo");

        Usuario u = switch (rol) {
            case "ESTUDIANTE"  -> new Estudiante(id, nombre, correo,
                    rs.getString("grado"),
                    rs.getString("codigo_estudiantil"));
            case "DOCENTE"     -> new Docente(id, nombre, correo,
                    rs.getString("area"));
            case "COORDINADOR" -> new Coordinador(id, nombre, correo,
                    rs.getString("dependencia"));
            default -> throw new IllegalStateException("Rol desconocido: " + rol);
        };
        if (!activo) u.deshabilitar();
        return u;
    }
}
