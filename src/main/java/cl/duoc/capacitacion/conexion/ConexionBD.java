package cl.duoc.capacitacion.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBD {

    // =====================================================================
    // EA3: completa los datos de conexión de tu laboratorio.
    //
    //   Formato de URL según el motor:
    //     MySQL  -> jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    //     Oracle -> jdbc:oracle:thin:@<servidor>:<puerto>/<servicio>
    // =====================================================================
    // [Fase 1] Datos de conexión (solo aquí; ninguna otra clase los conoce).
    // URL: jdbc:mysql://servidor:puerto/base. localhost:3306 es el MySQL
    // local y capacitacion es la base que crea el script del ejercicio.
    // USUARIO y CLAVE: los del MySQL del laboratorio (cambiarlos si difieren).
    private static final String URL = "jdbc:mysql://localhost:3306/capacitacion";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";

    private ConexionBD() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    // [Fase 1] Prueba de conexión: ejecutar esta clase como programa.
    // Imprime "Conexión OK" si los datos son correctos o el motivo del error.
    // try-with-resources cierra la conexión al terminar.
    public static void main(String[] args) {
        try (Connection conexion = getConnection()) {
            System.out.println("Conexión OK: " + conexion.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
