package cl.duoc.capacitacion.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Plantilla: copia este archivo como ConexionBD.java (clase ConexionBD) y completa tus datos.
// ConexionBD.java está en .gitignore; al repositorio solo sube este archivo.
public class ConexionBDExample {
    private static final String URL = "jdbc:mysql://localhost:3306/capacitacion";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";

    private ConexionBDExample() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void main(String[] args) {
        try (Connection conexion = getConnection()) {
            System.out.println("Conexión OK: " + conexion.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
