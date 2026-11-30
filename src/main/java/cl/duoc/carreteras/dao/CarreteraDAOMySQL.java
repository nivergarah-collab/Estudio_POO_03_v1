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

/**
 * Implementación de CarreteraDAO sobre MySQL (tabla carretera).
 * <p>
 * Orden en que se construyó esta clase:
 * <ol>
 *   <li>Fase 1: esqueleto. La clase implementa CarreteraDAO y sus cuatro métodos
 *       solo lanzan PersistenciaException("Operación no implementada"). Así el
 *       proyecto compila y MainController ya puede usarla.</li>
 *   <li>Fase 2: constantes de tipo, SQL_SELECT y SQL_INSERT, los dos métodos de
 *       apoyo (crearCarretera y asignarParametros) y las operaciones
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
public class CarreteraDAOMySQL implements CarreteraDAO {

    // ---------------------------------------------------------------------
    // [Fase 2] Tipos de la tabla tipo_carretera.
    // El script inserta 1 = Concesionada y 2 = Estatal. La columna id_tipo de la
    // tabla carretera es una clave foránea a esos valores, así que solo
    // pueden guardarse estos dos números.
    // ---------------------------------------------------------------------
    private static final int TIPO_CONCESIONADA = 1;
    private static final int TIPO_ESTATAL = 2;

    // ---------------------------------------------------------------------
    // Sentencias SQL. Se escriben una vez como constantes para no repetirlas.
    // El orden de las columnas en INSERT y UPDATE es el mismo a propósito:
    // así asignarParametros llena los ? del 1 al 8 en ambas sentencias.
    // ---------------------------------------------------------------------

    // [Fase 2] Lee todas las filas. ORDER BY id deja la tabla en orden de registro.
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, numero_pistas, longitud_km, tarifa_peaje, "
            + "iluminada, tag_habilitado, altitud_maxima FROM carretera ORDER BY id";

    // [Fase 2] El id no se envía: lo genera la base de datos (AUTO_INCREMENT).
    private static final String SQL_INSERT =
            "INSERT INTO carretera (id_tipo, codigo, numero_pistas, longitud_km, tarifa_peaje, "
            + "iluminada, tag_habilitado, altitud_maxima) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    // [Fase 3] Mismas 8 columnas que el INSERT; el id va al final, en el ? número 9.
    private static final String SQL_UPDATE =
            "UPDATE carretera SET id_tipo = ?, codigo = ?, numero_pistas = ?, longitud_km = ?, "
            + "tarifa_peaje = ?, iluminada = ?, tag_habilitado = ?, altitud_maxima = ? "
            + "WHERE id = ?";

    // [Fase 3] Elimina por identificador.
    private static final String SQL_DELETE = "DELETE FROM carretera WHERE id = ?";

    // ---------------------------------------------------------------------
    // [Fase 2] Obtener todas.
    // 1. Abre conexión, prepara el SELECT y lo ejecuta (los tres en el try).
    // 2. Recorre el ResultSet: cada fila se convierte en concesionada o estatal.
    // 3. Si la tabla está vacía, devuelve una lista vacía (no es un error).
    // ---------------------------------------------------------------------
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
            // Sin conexión o error de SQL: la ventana muestra este mensaje.
            throw new PersistenciaException("No se pudieron obtener las carreteras de la base de datos.", e);
        }
        return carreteras;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Insertar.
    // 1. Prepara el INSERT.
    // 2. asignarParametros llena los ? 1 a 8 según el tipo de carretera
    //    (incluido el TAG habilitado de la concesionada).
    // 3. executeUpdate envía la fila; el id lo pone la base de datos.
    // ---------------------------------------------------------------------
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

    // ---------------------------------------------------------------------
    // [Fase 3] Actualizar (por identificador).
    // 1. Prepara el UPDATE y reutiliza asignarParametros para los ? 1 a 8.
    // 2. El ? 9 es el id de la carretera que se modifica.
    // 3. executeUpdate devuelve cuántas filas cambió: si es 0, ese id no
    //    existe y se informa con PersistenciaException.
    // ---------------------------------------------------------------------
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
            throw new PersistenciaException("No se pudo eliminar la carretera con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la carretera con id " + id + ".");
        }
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: convierte la fila actual del ResultSet en un objeto.
    // id_tipo decide la subclase. Cada subclase usa solo sus columnas; las
    // del otro tipo vienen en NULL y no se leen.
    // El id se asigna al final con setId, porque los constructores no lo
    // reciben (vale 0 hasta que la carretera se almacena).
    // ---------------------------------------------------------------------
    private Carretera crearCarretera(ResultSet rs) throws SQLException {
        Carretera carretera;
        if (rs.getInt("id_tipo") == TIPO_CONCESIONADA) {
            CarreteraConcesionada concesionada = new CarreteraConcesionada(
                    rs.getString("codigo"),
                    rs.getInt("numero_pistas"),
                    rs.getDouble("longitud_km"),
                    rs.getDouble("tarifa_peaje"),
                    rs.getBoolean("iluminada"));
            // El TAG no está en el constructor: se asigna después con su set.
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

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: llena los ? 1 a 8 de SQL_INSERT y SQL_UPDATE.
    // ? 1 = id_tipo, ? 2 = codigo, ? 3 = numero_pistas, ? 4 = longitud_km,
    // ? 5 = tarifa_peaje, ? 6 = iluminada, ? 7 = tag_habilitado,
    // ? 8 = altitud_maxima.
    // Las columnas que no corresponden al tipo se envían como NULL con
    // setNull, para respetar el esquema (cada fila usa solo sus columnas).
    // ---------------------------------------------------------------------
    private void asignarParametros(PreparedStatement ps, Carretera carretera) throws SQLException {
        // Datos comunes a todas las carreteras.
        ps.setString(2, carretera.getCodigo());
        ps.setInt(3, carretera.getNumeroPistas());
        ps.setDouble(4, carretera.getLongitudKm());
        if (carretera instanceof CarreteraConcesionada concesionada) {
            // Concesionada: usa peaje, iluminada y TAG; altitud va en NULL.
            ps.setInt(1, TIPO_CONCESIONADA);
            ps.setDouble(5, concesionada.getTarifaPeaje());
            ps.setBoolean(6, concesionada.isIluminada());
            ps.setBoolean(7, concesionada.isTagHabilitado());
            ps.setNull(8, Types.DECIMAL);
        } else if (carretera instanceof CarreteraEstatal estatal) {
            // Estatal: usa altitud; los datos de la concesionada van en NULL.
            ps.setInt(1, TIPO_ESTATAL);
            ps.setNull(5, Types.DECIMAL);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setDouble(8, estatal.getAltitudMaxima());
        }
    }
}
