package cl.duoc.excursiones.dao;

import cl.duoc.excursiones.conexion.ConexionBD;
import cl.duoc.excursiones.model.Excursion;
import cl.duoc.excursiones.model.Kayak;
import cl.duoc.excursiones.model.Trekking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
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

    private static final String SQL_INSERT =
            "INSERT INTO excursion (id_tipo, codigo, participantes, distancia_km, desnivel_metros, "
            + "guia_bilingue, seguro_incluido, duracion_horas) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE excursion SET id_tipo = ?, codigo = ?, participantes = ?, distancia_km = ?, "
            + "desnivel_metros = ?, guia_bilingue = ?, seguro_incluido = ?, duracion_horas = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM excursion WHERE id = ?";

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
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, excursion);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la excursión " + excursion.getCodigo() + ".", e);
        }
    }

    // Actualizar
    @Override
    public void actualizar(Excursion excursion) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, excursion);
            ps.setInt(9, excursion.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la excursión " + excursion.getCodigo() + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo actualizar: no existe la excursión con id " + excursion.getId() + ".");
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
            throw new PersistenciaException("No se pudo eliminar la excursión con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la excursión con id " + id + ".");
        }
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

    // Apoyo: objeto -> parámetros 1 a 8 (insertar y actualizar)
    private void asignarParametros(PreparedStatement ps, Excursion excursion) throws SQLException {
        ps.setString(2, excursion.getCodigo());
        ps.setInt(3, excursion.getParticipantes());
        ps.setDouble(4, excursion.getDistanciaKm());
        if (excursion instanceof Trekking trekking) {
            ps.setInt(1, TIPO_TREKKING);
            ps.setDouble(5, trekking.getDesnivelMetros());
            ps.setBoolean(6, trekking.isGuiaBilingue());
            ps.setBoolean(7, trekking.isSeguroIncluido());
            ps.setNull(8, Types.DECIMAL);
        } else if (excursion instanceof Kayak kayak) {
            ps.setInt(1, TIPO_KAYAK);
            ps.setNull(5, Types.DECIMAL);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setDouble(8, kayak.getDuracionHoras());
        }
    }
}
