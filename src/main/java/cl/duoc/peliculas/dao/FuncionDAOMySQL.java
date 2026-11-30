package cl.duoc.peliculas.dao;

import cl.duoc.peliculas.conexion.ConexionBD;
import cl.duoc.peliculas.model.Funcion;
import cl.duoc.peliculas.model.FuncionPopular;
import cl.duoc.peliculas.model.FuncionRegular;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FuncionDAOMySQL implements FuncionDAO {

    // Tipos de la tabla tipo_funcion
    private static final int TIPO_REGULAR = 1;
    private static final int TIPO_POPULAR = 2;

    // Sentencias SQL
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, pelicula, duracion_min, entradas, sala, es_3d, distribuidora, "
            + "dias_en_cartelera, reembolsada FROM funcion ORDER BY id";

    // Obtener todas
    @Override
    public List<Funcion> obtenerTodos() throws PersistenciaException {
        List<Funcion> funciones = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                funciones.add(crearFuncion(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las funciones de la base de datos.", e);
        }
        return funciones;
    }

    // Insertar
    @Override
    public void insertar(Funcion funcion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Actualizar
    @Override
    public void actualizar(Funcion funcion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Eliminar
    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    // Apoyo: fila -> objeto
    private Funcion crearFuncion(ResultSet rs) throws SQLException {
        Funcion funcion;
        if (rs.getInt("id_tipo") == TIPO_REGULAR) {
            funcion = new FuncionRegular(
                    rs.getString("pelicula"),
                    rs.getInt("duracion_min"),
                    rs.getInt("entradas"),
                    rs.getString("sala"),
                    rs.getBoolean("es_3d"));
        } else {
            FuncionPopular popular = new FuncionPopular(
                    rs.getString("pelicula"),
                    rs.getInt("duracion_min"),
                    rs.getInt("entradas"),
                    rs.getString("distribuidora"),
                    rs.getInt("dias_en_cartelera"));
            if (rs.getBoolean("reembolsada")) {
                popular.marcarReembolsada();
            }
            funcion = popular;
        }
        funcion.setId(rs.getInt("id"));
        return funcion;
    }
}
