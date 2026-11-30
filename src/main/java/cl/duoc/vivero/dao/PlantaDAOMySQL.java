package cl.duoc.vivero.dao;

import cl.duoc.vivero.conexion.ConexionBD;
import cl.duoc.vivero.model.Planta;
import cl.duoc.vivero.model.PlantaExterior;
import cl.duoc.vivero.model.PlantaInterior;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
        throw new PersistenciaException("Operación no implementada");
    }

    // Actualizar
    @Override
    public void actualizar(Planta planta) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Eliminar
    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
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
}
