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

/**
 * Implementación de PlantaDAO sobre MySQL (tabla planta).
 * <p>
 * Orden en que se construyó esta clase:
 * <ol>
 *   <li>Fase 1: esqueleto. La clase implementa PlantaDAO y sus cuatro métodos
 *       solo lanzan PersistenciaException("Operación no implementada"). Así el
 *       proyecto compila y MainController ya puede usarla.</li>
 *   <li>Fase 2: constantes de tipo, SQL_SELECT y SQL_INSERT, los dos métodos de
 *       apoyo (crearPlanta y asignarParametros) y las operaciones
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
public class PlantaDAOMySQL implements PlantaDAO {

    // ---------------------------------------------------------------------
    // [Fase 2] Tipos de la tabla tipo_planta.
    // El script inserta 1 = Interior y 2 = Exterior. La columna id_tipo de la
    // tabla planta es una clave foránea a esos valores, así que solo
    // pueden guardarse estos dos números.
    // ---------------------------------------------------------------------
    private static final int TIPO_INTERIOR = 1;
    private static final int TIPO_EXTERIOR = 2;

    // ---------------------------------------------------------------------
    // Sentencias SQL. Se escriben una vez como constantes para no repetirlas.
    // El orden de las columnas en INSERT y UPDATE es el mismo a propósito:
    // así asignarParametros llena los ? del 1 al 8 en ambas sentencias.
    // ---------------------------------------------------------------------

    // [Fase 2] Lee todas las filas. ORDER BY id deja la tabla en orden de registro.
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, nombre, altura_cm, cantidad, volumen_maceta_litros, especie, "
            + "resistente_heladas, lista_para_despacho FROM planta ORDER BY id";

    // [Fase 2] El id no se envía: lo genera la base de datos (AUTO_INCREMENT).
    private static final String SQL_INSERT =
            "INSERT INTO planta (id_tipo, nombre, altura_cm, cantidad, volumen_maceta_litros, "
            + "especie, resistente_heladas, lista_para_despacho) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    // [Fase 3] Mismas 8 columnas que el INSERT; el id va al final, en el ? número 9.
    private static final String SQL_UPDATE =
            "UPDATE planta SET id_tipo = ?, nombre = ?, altura_cm = ?, cantidad = ?, "
            + "volumen_maceta_litros = ?, especie = ?, resistente_heladas = ?, "
            + "lista_para_despacho = ? "
            + "WHERE id = ?";

    // [Fase 3] Elimina por identificador.
    private static final String SQL_DELETE = "DELETE FROM planta WHERE id = ?";

    // ---------------------------------------------------------------------
    // [Fase 2] Obtener todas.
    // 1. Abre conexión, prepara el SELECT y lo ejecuta (los tres en el try).
    // 2. Recorre el ResultSet: cada fila se convierte en interior o exterior.
    // 3. Si la tabla está vacía, devuelve una lista vacía (no es un error).
    // ---------------------------------------------------------------------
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
            // Sin conexión o error de SQL: la ventana muestra este mensaje.
            throw new PersistenciaException("No se pudieron obtener las plantas de la base de datos.", e);
        }
        return plantas;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Insertar.
    // 1. Prepara el INSERT.
    // 2. asignarParametros llena los ? 1 a 8 según el tipo
    //    (incluido el dato lista para despacho de exterior).
    // 3. executeUpdate envía la fila; el id lo pone la base de datos.
    // ---------------------------------------------------------------------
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

    // ---------------------------------------------------------------------
    // [Fase 3] Actualizar (por identificador).
    // 1. Prepara el UPDATE y reutiliza asignarParametros para los ? 1 a 8.
    // 2. El ? 9 es el id de la planta que se modifica.
    // 3. executeUpdate devuelve cuántas filas cambió: si es 0, ese id no
    //    existe y se informa con PersistenciaException.
    // ---------------------------------------------------------------------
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
            throw new PersistenciaException("No se pudo eliminar la planta con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la planta con id " + id + ".");
        }
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: convierte la fila actual del ResultSet en un objeto.
    // id_tipo decide la subclase. Cada subclase usa solo sus columnas; las
    // del otro tipo vienen en NULL y no se leen.
    // El id se asigna al final con setId, porque los constructores no lo
    // reciben (vale 0 hasta que se almacena).
    // ---------------------------------------------------------------------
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
            // El dato lista para despacho no está en el constructor (parte en false):
            // si la fila lo tiene en true, se registra con marcarListaParaDespacho().
            if (rs.getBoolean("lista_para_despacho")) {
                exterior.marcarListaParaDespacho();
            }
            planta = exterior;
        }
        planta.setId(rs.getInt("id"));
        return planta;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: llena los ? 1 a 8 de SQL_INSERT y SQL_UPDATE.
    // ? 1 = id_tipo, ? 2 = nombre, ? 3 = altura_cm, ? 4 = cantidad, ? 5 =
    // volumen_maceta_litros, ? 6 = especie, ? 7 = resistente_heladas, ? 8 =
    // lista_para_despacho
    // Las columnas que no corresponden al tipo se envían como NULL con
    // setNull, para respetar el esquema (cada fila usa solo sus columnas).
    // ---------------------------------------------------------------------
    private void asignarParametros(PreparedStatement ps, Planta planta) throws SQLException {
        // Datos comunes.
        ps.setString(2, planta.getNombre());
        ps.setInt(3, planta.getAlturaCm());
        ps.setInt(4, planta.getCantidad());
        if (planta instanceof PlantaInterior interior) {
            // Interior: usa sus columnas; las de exterior van en NULL.
            ps.setInt(1, TIPO_INTERIOR);
            ps.setDouble(5, interior.getVolumenMacetaLitros());
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.BOOLEAN);
            ps.setNull(8, Types.BOOLEAN);
        } else if (planta instanceof PlantaExterior exterior) {
            // Exterior: usa sus columnas, incluido lista para despacho; las de interior van en NULL.
            ps.setInt(1, TIPO_EXTERIOR);
            ps.setNull(5, Types.DECIMAL);
            ps.setString(6, exterior.getEspecie());
            ps.setBoolean(7, exterior.isResistenteHeladas());
            ps.setBoolean(8, exterior.estaListaParaDespacho());
        }
    }
}
