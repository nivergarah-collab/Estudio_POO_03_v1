package cl.duoc.vivero.dao;

import cl.duoc.vivero.conexion.ConexionBD;
import cl.duoc.vivero.model.Planta;
import cl.duoc.vivero.model.PlantaExterior;
import cl.duoc.vivero.model.PlantaInterior;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PlantaDAOMySQL implements PlantaDAO {

    // Tipos de la tabla tipo_planta
    private static final int TIPO_INTERIOR = 1;
    private static final int TIPO_EXTERIOR = 2;

    // Sentencias SQL
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, nombre, altura_cm, cantidad, volumen_maceta_litros, especie, "
            + "resistente_heladas, lista_para_despacho FROM planta ORDER BY id";

    private static final String SQL_INSERT =
            "INSERT INTO planta (id_tipo, nombre, altura_cm, cantidad, volumen_maceta_litros, "
            + "especie, resistente_heladas, lista_para_despacho) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE planta SET id_tipo = ?, nombre = ?, altura_cm = ?, cantidad = ?, "
            + "volumen_maceta_litros = ?, especie = ?, resistente_heladas = ?, "
            + "lista_para_despacho = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM planta WHERE id = ?";

    // Obtener todas
    @Override
    public List<Planta> obtenerTodos() throws PersistenciaException {
        List<Planta> plantas = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                plantas.add(crearPlanta(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las plantas de la base de datos.", e);
        }
        return plantas;
    }

    // Insertar
    @Override
    public void insertar(Planta planta) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, planta);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la planta " + planta.getNombre() + ".", e);
        }
    }

    // Actualizar
    @Override
    public void actualizar(Planta planta) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, planta);
            ps.setInt(9, planta.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la planta " + planta.getNombre() + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo actualizar: no existe la planta con id " + planta.getId() + ".");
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
            throw new PersistenciaException("No se pudo eliminar la planta con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la planta con id " + id + ".");
        }
    }

    // Apoyo: fila -> objeto
    private Planta crearPlanta(ResultSet rs) throws SQLException {
        Planta planta;
        if (rs.getInt("id_tipo") == TIPO_INTERIOR) {
            planta = new PlantaInterior(
                    rs.getString("nombre"),
                    rs.getInt("altura_cm"),
                    rs.getInt("cantidad"),
                    rs.getDouble("volumen_maceta_litros"));
        } else {
            PlantaExterior exterior = new PlantaExterior(
                    rs.getString("nombre"),
                    rs.getInt("altura_cm"),
                    rs.getInt("cantidad"),
                    rs.getString("especie"),
                    rs.getBoolean("resistente_heladas"));
            if (rs.getBoolean("lista_para_despacho")) {
                exterior.marcarListaParaDespacho();
            }
            planta = exterior;
        }
        planta.setId(rs.getInt("id"));
        return planta;
    }

    // Apoyo: objeto -> parámetros 1 a 8 (insertar y actualizar)
    private void asignarParametros(PreparedStatement ps, Planta planta) throws SQLException {
        ps.setString(2, planta.getNombre());
        ps.setInt(3, planta.getAlturaCm());
        ps.setInt(4, planta.getCantidad());
        if (planta instanceof PlantaInterior interior) {
            ps.setInt(1, TIPO_INTERIOR);
            ps.setDouble(5, interior.getVolumenMacetaLitros());
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.BOOLEAN);
            ps.setNull(8, Types.BOOLEAN);
        } else if (planta instanceof PlantaExterior exterior) {
            ps.setInt(1, TIPO_EXTERIOR);
            ps.setNull(5, Types.DECIMAL);
            ps.setString(6, exterior.getEspecie());
            ps.setBoolean(7, exterior.isResistenteHeladas());
            ps.setBoolean(8, exterior.estaListaParaDespacho());
        }
    }
}
