package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.conexion.ConexionBD;
import cl.duoc.pataverde.model.Gato;
import cl.duoc.pataverde.model.Mascota;
import cl.duoc.pataverde.model.Perro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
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

    private static final String SQL_INSERT =
            "INSERT INTO mascota (id_tipo, nombre, edad, peso, raza, vacunado, "
            + "disponible_adopcion, vive_exterior) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE mascota SET id_tipo = ?, nombre = ?, edad = ?, peso = ?, raza = ?, "
            + "vacunado = ?, disponible_adopcion = ?, vive_exterior = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM mascota WHERE id = ?";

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
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, mascota);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la mascota " + mascota.getNombre() + ".", e);
        }
    }

    // Actualizar
    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, mascota);
            ps.setInt(9, mascota.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la mascota " + mascota.getNombre() + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo actualizar: no existe la mascota con id " + mascota.getId() + ".");
        }
    }

    // Eliminar
    @Override
    public void eliminar(int id) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la mascota con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la mascota con id " + id + ".");
        }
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

    // Apoyo: objeto -> parámetros 1 a 8 (insertar y actualizar)
    private void asignarParametros(PreparedStatement ps, Mascota mascota) throws SQLException {
        ps.setString(2, mascota.getNombre());
        ps.setInt(3, mascota.getEdad());
        ps.setDouble(4, mascota.getPeso());
        if (mascota instanceof Perro perro) {
            ps.setInt(1, TIPO_PERRO);
            ps.setString(5, perro.getRaza());
            ps.setBoolean(6, perro.isVacunado());
            ps.setBoolean(7, perro.isDisponibleAdopcion());
            ps.setNull(8, Types.BOOLEAN);
        } else if (mascota instanceof Gato gato) {
            ps.setInt(1, TIPO_GATO);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setBoolean(8, gato.isViveExterior());
        }
    }
}
