package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.conexion.ConexionBD;
import cl.duoc.pataverde.model.Gato;
import cl.duoc.pataverde.model.Mascota;
import cl.duoc.pataverde.model.Perro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOMySQL implements MascotaDAO {

    // Tipos de la tabla tipo_mascota
    private static final int TIPO_PERRO = 1;
    private static final int TIPO_GATO = 2;

    // Sentencias SQL
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, nombre, edad, peso, raza, vacunado, disponible_adopcion, "
            + "vive_exterior FROM mascota ORDER BY id";

    // Obtener todas
    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mascotas.add(crearMascota(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las mascotas de la base de datos.", e);
        }
        return mascotas;
    }

    // Insertar
    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Actualizar
    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Eliminar
    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Apoyo: fila -> objeto
    private Mascota crearMascota(ResultSet rs) throws SQLException {
        Mascota mascota;
        if (rs.getInt("id_tipo") == TIPO_PERRO) {
            mascota = new Perro(
                    rs.getString("nombre"),
                    rs.getInt("edad"),
                    rs.getDouble("peso"),
                    rs.getString("raza"),
                    rs.getBoolean("vacunado"),
                    rs.getBoolean("disponible_adopcion"));
        } else {
            mascota = new Gato(
                    rs.getString("nombre"),
                    rs.getInt("edad"),
                    rs.getDouble("peso"),
                    rs.getBoolean("vive_exterior"));
        }
        mascota.setId(rs.getInt("id"));
        return mascota;
    }
}
