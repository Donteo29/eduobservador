package repository;

import model.Usuario;
import java.util.List;

/**
 * Define las operaciones que cualquier repositorio de usuarios debe cumplir.
 *
 * <p>Gracias a esta interfaz, el resto del sistema no sabe si los datos
 * se guardan en PostgreSQL, en memoria o en cualquier otro lugar.
 * Solo habla con este contrato.</p>
 */
public interface UsuarioRepository {

    /**
     * Guarda un usuario nuevo con la contraseña por defecto {@code "1234"}.
     *
     * @param usuario El usuario a guardar.
     */
    void guardar(Usuario usuario);

    /**
     * Guarda un usuario nuevo con una contraseña personalizada.
     *
     * @param usuario    El usuario a guardar.
     * @param contrasena La contraseña que se le asignará.
     */
    void guardarConClave(Usuario usuario, String contrasena);

    /**
     * Busca un usuario por su ID o documento.
     *
     * @param id El ID a buscar.
     * @return El usuario encontrado, o {@code null} si no existe.
     */
    Usuario buscarPorId(String id);

    /**
     * Devuelve todos los usuarios registrados en el sistema.
     *
     * @return Lista de usuarios, vacía si no hay ninguno.
     */
    List<Usuario> listar();

    /**
     * Actualiza los datos de un usuario ya existente, sin cambiar su contraseña.
     *
     * @param usuario El usuario con los nuevos datos.
     */
    void actualizar(Usuario usuario);

    /**
     * Actualiza los datos de un usuario y también su contraseña,
     * pero solo si {@code nuevaContrasena} no es nula ni vacía.
     *
     * @param usuario          El usuario con los nuevos datos.
     * @param nuevaContrasena  La nueva contraseña, o {@code null} para no cambiarla.
     */
    void actualizarConClave(Usuario usuario, String nuevaContrasena);

    /**
     * Marca al usuario como inactivo. No lo borra, solo lo desactiva.
     *
     * @param id El ID del usuario a deshabilitar.
     */
    void deshabilitar(String id);

    /**
     * Reactiva un usuario que estaba deshabilitado.
     *
     * @param id El ID del usuario a habilitar.
     */
    void habilitar(String id);
}
