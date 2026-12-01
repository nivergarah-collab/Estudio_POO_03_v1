package cl.duoc.capacitacion.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Plantilla: copia este archivo como ConexionBD.java (clase ConexionBD) y completa tus datos.
// ConexionBD.java está en .gitignore; al repositorio solo sube este archivo.
/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBDExample {

    // =====================================================================
    // EA3: completa los datos de conexión de tu laboratorio.
    //
    //   Formato de URL según el motor:
    //     MySQL  -> jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    //     Oracle -> jdbc:oracle:thin:@<servidor>:<puerto>/<servicio>
    // =====================================================================
    private static final String URL = "jdbc:mysql://localhost:3306/capacitacion";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";

    private ConexionBDExample() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    // Prueba de conexión
    public static void main(String[] args) {
        try (Connection conexion = getConnection()) {
            System.out.println("Conexión OK: " + conexion.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
