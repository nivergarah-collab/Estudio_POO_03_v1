package cl.duoc.excursiones.dao;

import cl.duoc.excursiones.conexion.ConexionBD;
import cl.duoc.excursiones.model.Excursion;
import cl.duoc.excursiones.model.Kayak;
import cl.duoc.excursiones.model.Trekking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExcursionDAOMySQL implements ExcursionDAO {

    // Tipos de la tabla tipo_excursion
    private static final int TIPO_TREKKING = 1;
    private static final int TIPO_KAYAK = 2;

    // Sentencias SQL
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, participantes, distancia_km, desnivel_metros, "
            + "guia_bilingue, seguro_incluido, duracion_horas FROM excursion ORDER BY id";

    // Obtener todas
    @Override
    public List<Excursion> obtenerTodos() throws PersistenciaException {
        List<Excursion> excursiones = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                excursiones.add(crearExcursion(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las excursiones de la base de datos.", e);
        }
        return excursiones;
    }

    // Insertar
    @Override
    public void insertar(Excursion excursion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Actualizar
    @Override
    public void actualizar(Excursion excursion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Eliminar
    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Apoyo: fila -> objeto
    private Excursion crearExcursion(ResultSet rs) throws SQLException {
        Excursion excursion;
        if (rs.getInt("id_tipo") == TIPO_TREKKING) {
            excursion = new Trekking(
                    rs.getString("codigo"),
                    rs.getInt("participantes"),
                    rs.getDouble("distancia_km"),
                    rs.getDouble("desnivel_metros"),
                    rs.getBoolean("guia_bilingue"),
                    rs.getBoolean("seguro_incluido"));
        } else {
            excursion = new Kayak(
                    rs.getString("codigo"),
                    rs.getInt("participantes"),
                    rs.getDouble("distancia_km"),
                    rs.getDouble("duracion_horas"));
        }
        excursion.setId(rs.getInt("id"));
        return excursion;
    }
}
