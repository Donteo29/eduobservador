package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Punto central para obtener conexiones a la base de datos PostgreSQL.
 *
 * <p>Todos los repositorios llaman a {@link #obtener()} para conseguir
 * su conexión. Si necesitas cambiar la URL, usuario o contraseña de la BD,
 * solo tienes que tocar esta clase.</p>
 *
 * <p>Ajusta los valores de {@code URL}, {@code USUARIO} y {@code PASSWORD}
 * según tu instalación local de pgAdmin.</p>
 */
public class ConexionDB {

    /** URL de conexión a la base de datos. */
    private static final String URL      = "jdbc:postgresql://localhost:5432/eduobservador";

    /** Usuario de PostgreSQL. */
    private static final String USUARIO  = "postgres";

    /** Contraseña del usuario de PostgreSQL. */
    private static final String PASSWORD = "123456";

    /**
     * Abre y devuelve una nueva conexión a la base de datos.
     *
     * <p>El que llame este método es responsable de cerrar la conexión
     * cuando termine, preferiblemente con un bloque {@code try-with-resources}.</p>
     *
     * @return Una conexión activa a la base de datos.
     * @throws SQLException si no se puede establecer la conexión.
     */
    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
