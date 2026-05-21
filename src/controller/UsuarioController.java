package controller;

import model.Coordinador;
import model.Docente;
import model.Estudiante;
import model.Usuario;
import service.UsuarioService;

import java.util.List;

/**
 * Recibe las acciones del usuario desde la vista y las delega al servicio.
 *
 * <p>Este controlador no tiene lógica de negocio propia ni sabe cómo
 * se muestran los datos. Solo construye los objetos necesarios
 * y llama al servicio correspondiente.</p>
 */
public class UsuarioController {

    private final UsuarioService usuarioService;

    /**
     * Crea el controlador inyectando el servicio de usuarios.
     *
     * @param usuarioService El servicio que manejará la lógica.
     */
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Registra un nuevo estudiante en el sistema.
     *
     * @param id         ID o documento del estudiante.
     * @param nombre     Nombre completo.
     * @param correo     Correo electrónico.
     * @param grado      Grado escolar.
     * @param codigo     Código estudiantil.
     * @param contrasena Contraseña de acceso.
     */
    public void registrarEstudiante(String id, String nombre, String correo,
                                    String grado, String codigo, String contrasena) {
        usuarioService.registrarUsuario(new Estudiante(id, nombre, correo, grado, codigo), contrasena);
    }

    /**
     * Registra un nuevo docente en el sistema.
     *
     * @param id         ID o documento del docente.
     * @param nombre     Nombre completo.
     * @param correo     Correo electrónico.
     * @param area       Área de enseñanza.
     * @param contrasena Contraseña de acceso.
     */
    public void registrarDocente(String id, String nombre, String correo,
                                 String area, String contrasena) {
        usuarioService.registrarUsuario(new Docente(id, nombre, correo, area), contrasena);
    }

    /**
     * Registra un nuevo coordinador en el sistema.
     *
     * @param id          ID o documento del coordinador.
     * @param nombre      Nombre completo.
     * @param correo      Correo electrónico.
     * @param dependencia Dependencia institucional.
     * @param contrasena  Contraseña de acceso.
     */
    public void registrarCoordinador(String id, String nombre, String correo,
                                     String dependencia, String contrasena) {
        usuarioService.registrarUsuario(new Coordinador(id, nombre, correo, dependencia), contrasena);
    }

    /**
     * Busca un usuario por su ID.
     *
     * @param id El ID del usuario.
     * @return El usuario encontrado.
     * @throws IllegalArgumentException si no existe.
     */
    public Usuario buscarUsuario(String id) {
        return usuarioService.buscarUsuario(id);
    }

    /**
     * Desactiva la cuenta de un usuario.
     *
     * @param id El ID del usuario a deshabilitar.
     */
    public void deshabilitarUsuario(String id) {
        usuarioService.deshabilitarUsuario(id);
    }

    /**
     * Reactiva la cuenta de un usuario deshabilitado.
     *
     * @param id El ID del usuario a habilitar.
     */
    public void habilitarUsuario(String id) {
        usuarioService.habilitarUsuario(id);
    }

    /**
     * Edita los datos de un usuario sin cambiar su contraseña.
     *
     * @param id               ID del usuario.
     * @param nuevoNombre      Nuevo nombre (opcional).
     * @param nuevoCorreo      Nuevo correo (opcional).
     * @param campoEspecifico1 Grado (estudiante) o área (docente), opcional.
     * @param campoEspecifico2 Código estudiantil, solo para estudiantes (opcional).
     */
    public void editarUsuario(String id, String nuevoNombre, String nuevoCorreo,
                              String campoEspecifico1, String campoEspecifico2) {
        usuarioService.editarUsuario(id, nuevoNombre, nuevoCorreo, campoEspecifico1, campoEspecifico2, null);
    }

    /**
     * Edita los datos de un usuario incluyendo, opcionalmente, su contraseña.
     *
     * @param id               ID del usuario.
     * @param nuevoNombre      Nuevo nombre (opcional).
     * @param nuevoCorreo      Nuevo correo (opcional).
     * @param campoEspecifico1 Grado (estudiante) o área (docente), opcional.
     * @param campoEspecifico2 Código estudiantil, solo para estudiantes (opcional).
     * @param nuevaContrasena  Nueva contraseña (opcional).
     */
    public void editarUsuario(String id, String nuevoNombre, String nuevoCorreo,
                              String campoEspecifico1, String campoEspecifico2,
                              String nuevaContrasena) {
        usuarioService.editarUsuario(id, nuevoNombre, nuevoCorreo, campoEspecifico1, campoEspecifico2, nuevaContrasena);
    }

    /**
     * Devuelve todos los usuarios registrados en el sistema.
     *
     * @return Lista de usuarios.
     */
    public List<Usuario> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }
}
