package service;

import model.Docente;
import model.Estudiante;
import model.Usuario;
import repository.UsuarioRepository;

import java.util.List;

/**
 * Contiene la lógica de negocio relacionada con los usuarios.
 *
 * <p>Esta clase no sabe nada de la interfaz ni de la base de datos;
 * solo aplica las reglas del sistema. Por ejemplo, que no se puede
 * registrar dos usuarios con el mismo ID.</p>
 */
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    /**
     * Crea el servicio inyectando el repositorio que usará para persistir datos.
     *
     * @param usuarioRepository El repositorio de usuarios.
     */
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Registra un nuevo usuario con la contraseña por defecto {@code "1234"}.
     * Lanza una excepción si ya existe un usuario con ese ID.
     *
     * @param usuario El usuario a registrar.
     * @throws IllegalArgumentException si el ID ya está en uso.
     */
    public void registrarUsuario(Usuario usuario) {
        registrarUsuario(usuario, "1234");
    }

    /**
     * Registra un nuevo usuario con una contraseña personalizada.
     * Lanza una excepción si ya existe un usuario con ese ID.
     *
     * @param usuario    El usuario a registrar.
     * @param contrasena La contraseña que se le asignará.
     * @throws IllegalArgumentException si el ID ya está en uso.
     */
    public void registrarUsuario(Usuario usuario, String contrasena) {
        if (usuarioRepository.buscarPorId(usuario.getId()) != null) {
            throw new IllegalArgumentException("Ya existe un usuario con ese id: " + usuario.getId());
        }
        usuarioRepository.guardarConClave(usuario, contrasena);
    }

    /**
     * Busca un usuario por su ID. Lanza una excepción si no lo encuentra.
     *
     * @param id El ID del usuario.
     * @return El usuario encontrado.
     * @throws IllegalArgumentException si no existe ningún usuario con ese ID.
     */
    public Usuario buscarUsuario(String id) {
        Usuario usuario = usuarioRepository.buscarPorId(id);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado: " + id);
        }
        return usuario;
    }

    /**
     * Busca un usuario garantizando que sea un estudiante.
     *
     * @param id El ID del usuario.
     * @return El estudiante encontrado.
     * @throws IllegalArgumentException si no existe o no es un estudiante.
     */
    public Estudiante buscarEstudiante(String id) {
        Usuario usuario = buscarUsuario(id);
        if (!(usuario instanceof Estudiante estudiante)) {
            throw new IllegalArgumentException("El usuario no es un estudiante: " + id);
        }
        return estudiante;
    }

    /**
     * Desactiva la cuenta de un usuario. No lo elimina, solo lo marca
     * como inactivo para que no pueda iniciar sesión.
     *
     * @param id El ID del usuario a deshabilitar.
     * @throws IllegalArgumentException si no existe ningún usuario con ese ID.
     */
    public void deshabilitarUsuario(String id) {
        buscarUsuario(id); // verifica que el usuario existe antes de continuar
        usuarioRepository.deshabilitar(id);
    }

    /**
     * Reactiva la cuenta de un usuario que estaba deshabilitado.
     *
     * @param id El ID del usuario a habilitar.
     * @throws IllegalArgumentException si no existe ningún usuario con ese ID.
     */
    public void habilitarUsuario(String id) {
        buscarUsuario(id); // verifica que el usuario existe antes de continuar
        usuarioRepository.habilitar(id);
    }

    /**
     * Edita los datos de un usuario sin cambiar su contraseña.
     *
     * <p>Para estudiantes: {@code campoEspecifico1} es el grado,
     * {@code campoEspecifico2} es el código estudiantil.
     * Para docentes: {@code campoEspecifico1} es el área.
     * Los campos nulos o vacíos se ignoran (no se sobreescriben).</p>
     *
     * @param id               ID del usuario a editar.
     * @param nuevoNombre      Nuevo nombre completo (opcional).
     * @param nuevoCorreo      Nuevo correo (opcional).
     * @param campoEspecifico1 Campo específico según el rol (opcional).
     * @param campoEspecifico2 Segundo campo específico, solo para estudiantes (opcional).
     */
    public void editarUsuario(String id, String nuevoNombre, String nuevoCorreo,
                              String campoEspecifico1, String campoEspecifico2) {
        editarUsuario(id, nuevoNombre, nuevoCorreo, campoEspecifico1, campoEspecifico2, null);
    }

    /**
     * Edita los datos de un usuario incluyendo, opcionalmente, su contraseña.
     *
     * @param id               ID del usuario a editar.
     * @param nuevoNombre      Nuevo nombre completo (opcional).
     * @param nuevoCorreo      Nuevo correo (opcional).
     * @param campoEspecifico1 Campo específico según el rol (opcional).
     * @param campoEspecifico2 Segundo campo específico, solo para estudiantes (opcional).
     * @param nuevaContrasena  Nueva contraseña (opcional, se ignora si es nula o vacía).
     */
    public void editarUsuario(String id, String nuevoNombre, String nuevoCorreo,
                              String campoEspecifico1, String campoEspecifico2,
                              String nuevaContrasena) {
        Usuario usuario = buscarUsuario(id);

        if (nuevoNombre != null && !nuevoNombre.isBlank())
            usuario.setNombreCompleto(nuevoNombre.trim());
        if (nuevoCorreo != null && !nuevoCorreo.isBlank())
            usuario.setCorreo(nuevoCorreo.trim());

        if (usuario instanceof Estudiante e) {
            if (campoEspecifico1 != null && !campoEspecifico1.isBlank())
                e.setGrado(campoEspecifico1.trim());
            if (campoEspecifico2 != null && !campoEspecifico2.isBlank())
                e.setCodigoEstudiantil(campoEspecifico2.trim());
        } else if (usuario instanceof Docente d) {
            if (campoEspecifico1 != null && !campoEspecifico1.isBlank())
                d.setArea(campoEspecifico1.trim());
        }

        usuarioRepository.actualizarConClave(usuario, nuevaContrasena);
    }

    /**
     * Devuelve todos los usuarios registrados en el sistema.
     *
     * @return Lista de usuarios, vacía si no hay ninguno.
     */
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.listar();
    }
}
