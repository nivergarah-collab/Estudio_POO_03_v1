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

/**
 * Implementación de FuncionDAO sobre MySQL (tabla funcion).
 * <p>
 * Orden en que se construyó esta clase:
 * <ol>
 *   <li>Fase 1: esqueleto. La clase implementa FuncionDAO y sus cuatro métodos
 *       solo lanzan PersistenciaException("Operación no implementada"). Así el
 *       proyecto compila y MainController ya puede usarla.</li>
 *   <li>Fase 2: constantes de tipo, SQL_SELECT y SQL_INSERT, los dos métodos de
 *       apoyo (crearFuncion y asignarParametros) y las operaciones
 *       obtenerTodos e insertar.</li>
 *   <li>Fase 3: SQL_UPDATE y SQL_DELETE y las operaciones actualizar y eliminar,
 *       que reutilizan asignarParametros.</li>
 * </ol>
 * Reglas que cumplen todas las operaciones:
 * <ul>
 *   <li>SQL parametrizado: un ? por cada valor, nunca concatenar datos.</li>
 *   <li>try-with-resources: la conexión, el PreparedStatement y el ResultSet se
 *       cierran solos al terminar, incluso si ocurre un error.</li>
 *   <li>Toda SQLException se convierte en PersistenciaException con un mensaje
 *       que dice qué operación falló; la ventana muestra ese mensaje.</li>
 * </ul>
 */
public class FuncionDAOMySQL implements FuncionDAO {

    // ---------------------------------------------------------------------
    // [Fase 2] Tipos de la tabla tipo_funcion.
    // El script inserta 1 = Función regular y 2 = Función popular. La columna id_tipo de la
    // tabla funcion es una clave foránea a esos valores, así que solo
    // pueden guardarse estos dos números.
    // ---------------------------------------------------------------------
    private static final int TIPO_REGULAR = 1;
    private static final int TIPO_POPULAR = 2;

    // ---------------------------------------------------------------------
    // Sentencias SQL. Se escriben una vez como constantes para no repetirlas.
    // El orden de las columnas en INSERT y UPDATE es el mismo a propósito:
    // así asignarParametros llena los ? del 1 al 9 en ambas sentencias.
    // ---------------------------------------------------------------------

    // [Fase 2] Lee todas las filas. ORDER BY id deja la tabla en orden de registro.
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, pelicula, duracion_min, entradas, sala, es_3d, distribuidora, "
            + "dias_en_cartelera, reembolsada FROM funcion ORDER BY id";

    // [Fase 2] El id no se envía: lo genera la base de datos (AUTO_INCREMENT).
    private static final String SQL_INSERT =
            "INSERT INTO funcion (id_tipo, pelicula, duracion_min, entradas, sala, es_3d, "
            + "distribuidora, dias_en_cartelera, reembolsada) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    // [Fase 3] Mismas 9 columnas que el INSERT; el id va al final, en el ? número 10.
    private static final String SQL_UPDATE =
            "UPDATE funcion SET id_tipo = ?, pelicula = ?, duracion_min = ?, entradas = ?, "
            + "sala = ?, es_3d = ?, distribuidora = ?, dias_en_cartelera = ?, reembolsada = ? "
            + "WHERE id = ?";

    // [Fase 3] Elimina por identificador.
    private static final String SQL_DELETE = "DELETE FROM funcion WHERE id = ?";

    // ---------------------------------------------------------------------
    // [Fase 2] Obtener todas.
    // 1. Abre conexión, prepara el SELECT y lo ejecuta (los tres en el try).
    // 2. Recorre el ResultSet: cada fila se convierte en regular o popular.
    // 3. Si la tabla está vacía, devuelve una lista vacía (no es un error).
    // ---------------------------------------------------------------------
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
            // Sin conexión o error de SQL: la ventana muestra este mensaje.
            throw new PersistenciaException("No se pudieron obtener las funciones de la base de datos.", e);
        }
        return funciones;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Insertar.
    // 1. Prepara el INSERT.
    // 2. asignarParametros llena los ? 1 a 9 según el tipo
    //    (incluido el dato entradas reembolsadas de función popular).
    // 3. executeUpdate envía la fila; el id lo pone la base de datos.
    // ---------------------------------------------------------------------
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

    // ---------------------------------------------------------------------
    // [Fase 3] Actualizar (por identificador).
    // 1. Prepara el UPDATE y reutiliza asignarParametros para los ? 1 a 9.
    // 2. El ? 10 es el id de la función que se modifica.
    // 3. executeUpdate devuelve cuántas filas cambió: si es 0, ese id no
    //    existe y se informa con PersistenciaException.
    // ---------------------------------------------------------------------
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

    // ---------------------------------------------------------------------
    // [Fase 3] Eliminar (por identificador).
    // 1. Prepara el DELETE con el id en el ? 1.
    // 2. Si no borró ninguna fila, el id no existe: se informa.
    // ---------------------------------------------------------------------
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

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: convierte la fila actual del ResultSet en un objeto.
    // id_tipo decide la subclase. Cada subclase usa solo sus columnas; las
    // del otro tipo vienen en NULL y no se leen.
    // El id se asigna al final con setId, porque los constructores no lo
    // reciben (vale 0 hasta que se almacena).
    // ---------------------------------------------------------------------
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
            // El dato entradas reembolsadas no está en el constructor (parte en false):
            // si la fila lo tiene en true, se registra con marcarReembolsada().
            if (rs.getBoolean("reembolsada")) {
                popular.marcarReembolsada();
            }
            funcion = popular;
        }
        funcion.setId(rs.getInt("id"));
        return funcion;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: llena los ? 1 a 9 de SQL_INSERT y SQL_UPDATE.
    // ? 1 = id_tipo, ? 2 = pelicula, ? 3 = duracion_min, ? 4 = entradas, ? 5
    // = sala, ? 6 = es_3d, ? 7 = distribuidora, ? 8 = dias_en_cartelera, ? 9
    // = reembolsada
    // Las columnas que no corresponden al tipo se envían como NULL con
    // setNull, para respetar el esquema (cada fila usa solo sus columnas).
    // ---------------------------------------------------------------------
    private void asignarParametros(PreparedStatement ps, Funcion funcion) throws SQLException {
        // Datos comunes.
        ps.setString(2, funcion.getPelicula());
        ps.setInt(3, funcion.getDuracionMin());
        ps.setInt(4, funcion.getEntradas());
        if (funcion instanceof FuncionRegular regular) {
            // Función regular: usa sus columnas; las de función popular van en NULL.
            ps.setInt(1, TIPO_REGULAR);
            ps.setString(5, regular.getSala());
            ps.setBoolean(6, regular.isEs3D());
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.BOOLEAN);
        } else if (funcion instanceof FuncionPopular popular) {
            // Función popular: usa sus columnas, incluido entradas reembolsadas; las de función regular van en NULL.
            ps.setInt(1, TIPO_POPULAR);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setString(7, popular.getDistribuidora());
            ps.setInt(8, popular.getDiasEnCartelera());
            ps.setBoolean(9, popular.estaReembolsada());
        }
    }
}
