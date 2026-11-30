package cl.duoc.carreteras.dao;

import cl.duoc.carreteras.conexion.ConexionBD;
import cl.duoc.carreteras.model.Carretera;
import cl.duoc.carreteras.model.CarreteraConcesionada;
import cl.duoc.carreteras.model.CarreteraEstatal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CarreteraDAOMySQL implements CarreteraDAO {

    // Tipos de la tabla tipo_carretera
    private static final int TIPO_CONCESIONADA = 1;
    private static final int TIPO_ESTATAL = 2;

    // Sentencias SQL
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, numero_pistas, longitud_km, tarifa_peaje, "
            + "iluminada, tag_habilitado, altitud_maxima FROM carretera ORDER BY id";

    private static final String SQL_INSERT =
            "INSERT INTO carretera (id_tipo, codigo, numero_pistas, longitud_km, tarifa_peaje, "
            + "iluminada, tag_habilitado, altitud_maxima) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE carretera SET id_tipo = ?, codigo = ?, numero_pistas = ?, longitud_km = ?, "
            + "tarifa_peaje = ?, iluminada = ?, tag_habilitado = ?, altitud_maxima = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM carretera WHERE id = ?";

    // Obtener todas
    @Override
    public List<Carretera> obtenerTodos() throws PersistenciaException {
        List<Carretera> carreteras = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                carreteras.add(crearCarretera(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las carreteras de la base de datos.", e);
        }
        return carreteras;
    }

    // Insertar
    @Override
    public void insertar(Carretera carretera) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, carretera);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la carretera " + carretera.getCodigo() + ".", e);
        }
    }

    // Actualizar
    @Override
    public void actualizar(Carretera carretera) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, carretera);
            ps.setInt(9, carretera.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la carretera " + carretera.getCodigo() + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo actualizar: no existe la carretera con id " + carretera.getId() + ".");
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
            throw new PersistenciaException("No se pudo eliminar la carretera con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la carretera con id " + id + ".");
        }
    }

    // Apoyo: fila -> objeto
    private Carretera crearCarretera(ResultSet rs) throws SQLException {
        Carretera carretera;
        if (rs.getInt("id_tipo") == TIPO_CONCESIONADA) {
            CarreteraConcesionada concesionada = new CarreteraConcesionada(
                    rs.getString("codigo"),
                    rs.getInt("numero_pistas"),
                    rs.getDouble("longitud_km"),
                    rs.getDouble("tarifa_peaje"),
                    rs.getBoolean("iluminada"));
            concesionada.setTagHabilitado(rs.getBoolean("tag_habilitado"));
            carretera = concesionada;
        } else {
            carretera = new CarreteraEstatal(
                    rs.getString("codigo"),
                    rs.getInt("numero_pistas"),
                    rs.getDouble("longitud_km"),
                    rs.getDouble("altitud_maxima"));
        }
        carretera.setId(rs.getInt("id"));
        return carretera;
    }

    // Apoyo: objeto -> parámetros 1 a 8 (insertar y actualizar)
    private void asignarParametros(PreparedStatement ps, Carretera carretera) throws SQLException {
        ps.setString(2, carretera.getCodigo());
        ps.setInt(3, carretera.getNumeroPistas());
        ps.setDouble(4, carretera.getLongitudKm());
        if (carretera instanceof CarreteraConcesionada concesionada) {
            ps.setInt(1, TIPO_CONCESIONADA);
            ps.setDouble(5, concesionada.getTarifaPeaje());
            ps.setBoolean(6, concesionada.isIluminada());
            ps.setBoolean(7, concesionada.isTagHabilitado());
            ps.setNull(8, Types.DECIMAL);
        } else if (carretera instanceof CarreteraEstatal estatal) {
            ps.setInt(1, TIPO_ESTATAL);
            ps.setNull(5, Types.DECIMAL);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setDouble(8, estatal.getAltitudMaxima());
        }
    }
}
