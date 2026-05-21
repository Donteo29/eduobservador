import model.Coordinador;
import model.Docente;
import model.Estudiante;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para el modelo de usuarios de EduObservador.
 *
 * <p>Verifica que las tres clases concretas de usuario —{@link Estudiante},
 * {@link Docente} y {@link Coordinador}— se comporten correctamente:
 * que se inicialicen bien al crearlas, que devuelvan el rol correcto,
 * que los setters modifiquen los campos esperados, y que los permisos
 * de cada rol estén bien definidos (por ejemplo, que un estudiante no
 * pueda registrar observaciones).</p>
 *
 * <p>Estas pruebas no necesitan base de datos ni interfaz gráfica:
 * trabajan directamente con los objetos del modelo.</p>
 *
 * @author EduObservador
 * @version 4.0
 */
@DisplayName("Pruebas del modelo Usuario")
class UsuarioTest {

    // ─────────────────────────────────────────
    // Estudiante
    // ─────────────────────────────────────────

    /**
     * Verifica que al crear un estudiante con todos sus datos, cada campo
     * queda guardado correctamente y el estado inicial es "activo".
     */
    @Test
    @DisplayName("Estudiante: constructor inicializa todos los campos correctamente")
    void estudianteCreadoConDatosCorrectos() {
        Estudiante e = new Estudiante("E001", "Juan Pérez", "juan@edu.co", "10A", "2024001");
        assertEquals("E001",      e.getId());
        assertEquals("Juan Pérez", e.getNombreCompleto());
        assertEquals("juan@edu.co", e.getCorreo());
        assertEquals("10A",        e.getGrado());
        assertEquals("2024001",    e.getCodigoEstudiantil());
        assertTrue(e.isActivo(),   "El estudiante debe estar activo por defecto");
    }

    /**
     * Verifica que {@code getRol()} devuelve exactamente {@code "ESTUDIANTE"},
     * para que el sistema de login pueda identificar el rol correctamente.
     */
    @Test
    @DisplayName("Estudiante: getRol retorna ESTUDIANTE")
    void estudianteGetRol() {
        Estudiante e = new Estudiante("E002", "Ana Gómez", "ana@edu.co", "9B", "2024002");
        assertEquals("ESTUDIANTE", e.getRol());
    }

    /**
     * Confirma que un estudiante no tiene permiso para registrar observaciones.
     * Eso es trabajo del docente o del coordinador, no del alumno.
     */
    @Test
    @DisplayName("Estudiante: no puede registrar observaciones")
    void estudianteNoPuedeRegistrarObservacion() {
        Estudiante e = new Estudiante("E003", "Luis", "luis@edu.co", "8C", "2024003");
        assertFalse(e.puedeRegistrarObservacion());
    }

    /**
     * Verifica que los setters de grado y código estudiantil actualizan los campos,
     * lo cual es necesario cuando el coordinador edita los datos del estudiante.
     */
    @Test
    @DisplayName("Estudiante: setGrado y setCodigoEstudiantil modifican los campos")
    void estudianteSetters() {
        Estudiante e = new Estudiante("E004", "Maria", "m@edu.co", "7A", "OLD");
        e.setGrado("11B");
        e.setCodigoEstudiantil("NUEVO123");
        assertEquals("11B",        e.getGrado());
        assertEquals("NUEVO123",   e.getCodigoEstudiantil());
    }

    /**
     * Verifica que al deshabilitar un estudiante su estado pasa de activo a inactivo,
     * lo que impide que pueda iniciar sesión o aparecer en listados activos.
     */
    @Test
    @DisplayName("Estudiante: deshabilitar cambia activo a false")
    void estudianteDeshabilitar() {
        Estudiante e = new Estudiante("E005", "Pedro", "p@edu.co", "6A", "2024005");
        assertTrue(e.isActivo());
        e.deshabilitar();
        assertFalse(e.isActivo());
    }

    /**
     * Verifica que los setters de nombre y correo funcionen correctamente,
     * útil cuando el coordinador actualiza los datos de contacto del estudiante.
     */
    @Test
    @DisplayName("Estudiante: setNombreCompleto y setCorreo funcionan")
    void estudianteSetNombreYCorreo() {
        Estudiante e = new Estudiante("E006", "Viejo Nombre", "viejo@edu.co", "5B", "2024006");
        e.setNombreCompleto("Nuevo Nombre");
        e.setCorreo("nuevo@edu.co");
        assertEquals("Nuevo Nombre", e.getNombreCompleto());
        assertEquals("nuevo@edu.co", e.getCorreo());
    }

    // ─────────────────────────────────────────
    // Docente
    // ─────────────────────────────────────────

    /**
     * Verifica que al crear un docente con todos sus datos, cada campo
     * queda guardado correctamente y el estado inicial es "activo".
     */
    @Test
    @DisplayName("Docente: constructor inicializa todos los campos correctamente")
    void docenteCreadoConDatosCorrectos() {
        Docente d = new Docente("D001", "Prof. García", "garcia@edu.co", "Matemáticas");
        assertEquals("D001",          d.getId());
        assertEquals("Prof. García",  d.getNombreCompleto());
        assertEquals("garcia@edu.co", d.getCorreo());
        assertEquals("Matemáticas",   d.getArea());
        assertTrue(d.isActivo());
    }

    /**
     * Verifica que {@code getRol()} devuelve exactamente {@code "DOCENTE"},
     * para que el sistema de login lo redirija a su menú correspondiente.
     */
    @Test
    @DisplayName("Docente: getRol retorna DOCENTE")
    void docenteGetRol() {
        Docente d = new Docente("D002", "Prof. López", "lopez@edu.co", "Lengua");
        assertEquals("DOCENTE", d.getRol());
    }

    /**
     * Confirma que un docente sí tiene permiso para registrar observaciones,
     * que es una de sus principales responsabilidades en el sistema.
     */
    @Test
    @DisplayName("Docente: puede registrar observaciones")
    void docentePuedeRegistrarObservacion() {
        Docente d = new Docente("D003", "Prof. Mora", "mora@edu.co", "Ciencias");
        assertTrue(d.puedeRegistrarObservacion());
    }

    /**
     * Verifica que el setter de área funciona correctamente,
     * por si un docente cambia de asignatura durante el año escolar.
     */
    @Test
    @DisplayName("Docente: setArea modifica el área")
    void docenteSetArea() {
        Docente d = new Docente("D004", "Prof. Ruiz", "ruiz@edu.co", "Historia");
        d.setArea("Geografía");
        assertEquals("Geografía", d.getArea());
    }

    // ─────────────────────────────────────────
    // Coordinador
    // ─────────────────────────────────────────

    /**
     * Verifica que al crear un coordinador con todos sus datos, cada campo
     * queda guardado correctamente y el estado inicial es "activo".
     */
    @Test
    @DisplayName("Coordinador: constructor inicializa todos los campos correctamente")
    void coordinadorCreadoConDatosCorrectos() {
        Coordinador c = new Coordinador("C001", "Coord. Ramos", "ramos@edu.co", "Rectoría");
        assertEquals("C001",         c.getId());
        assertEquals("Coord. Ramos", c.getNombreCompleto());
        assertEquals("ramos@edu.co", c.getCorreo());
        assertEquals("Rectoría",     c.getDependencia());
        assertTrue(c.isActivo());
    }

    /**
     * Verifica que {@code getRol()} devuelve exactamente {@code "COORDINADOR"},
     * para que el sistema lo redirija al menú con todos los módulos disponibles.
     */
    @Test
    @DisplayName("Coordinador: getRol retorna COORDINADOR")
    void coordinadorGetRol() {
        Coordinador c = new Coordinador("C002", "Coord. Silva", "silva@edu.co", "Convivencia");
        assertEquals("COORDINADOR", c.getRol());
    }

    /**
     * Confirma que un coordinador puede registrar observaciones,
     * ya que tiene las mismas capacidades que un docente más las de administración.
     */
    @Test
    @DisplayName("Coordinador: puede registrar observaciones")
    void coordinadorPuedeRegistrarObservacion() {
        Coordinador c = new Coordinador("C003", "Coord. Torres", "torres@edu.co", "Académica");
        assertTrue(c.puedeRegistrarObservacion());
    }
}
