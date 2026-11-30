package cl.duoc.peliculas.dao;

import cl.duoc.peliculas.conexion.ConexionBD;
import cl.duoc.peliculas.model.Funcion;
import cl.duoc.peliculas.model.FuncionPopular;
import cl.duoc.peliculas.model.FuncionRegular;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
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

    private static final String SQL_INSERT =
            "INSERT INTO funcion (id_tipo, pelicula, duracion_min, entradas, sala, es_3d, "
            + "distribuidora, dias_en_cartelera, reembolsada) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE funcion SET id_tipo = ?, pelicula = ?, duracion_min = ?, entradas = ?, "
            + "sala = ?, es_3d = ?, distribuidora = ?, dias_en_cartelera = ?, reembolsada = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM funcion WHERE id = ?";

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
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, funcion);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la función " + funcion.getPelicula() + ".", e);
        }
    }

    // Actualizar
    @Override
    public void actualizar(Funcion funcion) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, funcion);
            ps.setInt(10, funcion.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la función " + funcion.getPelicula() + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo actualizar: no existe la función con id " + funcion.getId() + ".");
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
            throw new PersistenciaException("No se pudo eliminar la función con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la función con id " + id + ".");
        }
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

    // Apoyo: objeto -> parámetros 1 a 9 (insertar y actualizar)
    private void asignarParametros(PreparedStatement ps, Funcion funcion) throws SQLException {
        ps.setString(2, funcion.getPelicula());
        ps.setInt(3, funcion.getDuracionMin());
        ps.setInt(4, funcion.getEntradas());
        if (funcion instanceof FuncionRegular regular) {
            ps.setInt(1, TIPO_REGULAR);
            ps.setString(5, regular.getSala());
            ps.setBoolean(6, regular.isEs3D());
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.BOOLEAN);
        } else if (funcion instanceof FuncionPopular popular) {
            ps.setInt(1, TIPO_POPULAR);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setString(7, popular.getDistribuidora());
            ps.setInt(8, popular.getDiasEnCartelera());
            ps.setBoolean(9, popular.estaReembolsada());
        }
    }
}
