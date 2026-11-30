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

/**
 * Implementación de ExcursionDAO sobre MySQL (tabla excursion).
 * <p>
 * Orden en que se construyó esta clase:
 * <ol>
 *   <li>Fase 1: esqueleto. La clase implementa ExcursionDAO y sus cuatro métodos
 *       solo lanzan PersistenciaException("Operación no implementada"). Así el
 *       proyecto compila y MainController ya puede usarla.</li>
 *   <li>Fase 2: constantes de tipo, SQL_SELECT y SQL_INSERT, los dos métodos de
 *       apoyo (crearExcursion y asignarParametros) y las operaciones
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
public class ExcursionDAOMySQL implements ExcursionDAO {

    // ---------------------------------------------------------------------
    // [Fase 2] Tipos de la tabla tipo_excursion.
    // El script inserta 1 = Trekking y 2 = Kayak. La columna id_tipo de la
    // tabla excursion es una clave foránea a esos valores, así que solo
    // pueden guardarse estos dos números.
    // ---------------------------------------------------------------------
    private static final int TIPO_TREKKING = 1;
    private static final int TIPO_KAYAK = 2;

    // ---------------------------------------------------------------------
    // Sentencias SQL. Se escriben una vez como constantes para no repetirlas.
    // El orden de las columnas en INSERT y UPDATE es el mismo a propósito:
    // así asignarParametros llena los ? del 1 al 8 en ambas sentencias.
    // ---------------------------------------------------------------------

    // [Fase 2] Lee todas las filas. ORDER BY id deja la tabla en orden de registro.
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, participantes, distancia_km, desnivel_metros, "
            + "guia_bilingue, seguro_incluido, duracion_horas FROM excursion ORDER BY id";

    // [Fase 2] El id no se envía: lo genera la base de datos (AUTO_INCREMENT).
    private static final String SQL_INSERT =
            "INSERT INTO excursion (id_tipo, codigo, participantes, distancia_km, desnivel_metros, "
            + "guia_bilingue, seguro_incluido, duracion_horas) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    // [Fase 3] Mismas 8 columnas que el INSERT; el id va al final, en el ? número 9.
    private static final String SQL_UPDATE =
            "UPDATE excursion SET id_tipo = ?, codigo = ?, participantes = ?, distancia_km = ?, "
            + "desnivel_metros = ?, guia_bilingue = ?, seguro_incluido = ?, duracion_horas = ? "
            + "WHERE id = ?";

    // [Fase 3] Elimina por identificador.
    private static final String SQL_DELETE = "DELETE FROM excursion WHERE id = ?";

    // ---------------------------------------------------------------------
    // [Fase 2] Obtener todas.
    // 1. Abre conexión, prepara el SELECT y lo ejecuta (los tres en el try).
    // 2. Recorre el ResultSet: cada fila se convierte en Trekking o Kayak.
    // 3. Si la tabla está vacía, devuelve una lista vacía (no es un error).
    // ---------------------------------------------------------------------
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
            // Sin conexión o error de SQL: la ventana muestra este mensaje.
            throw new PersistenciaException("No se pudieron obtener las excursiones de la base de datos.", e);
        }
        return excursiones;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Insertar.
    // 1. Prepara el INSERT.
    // 2. asignarParametros llena los ? 1 a 8 según el tipo de excursión.
    // 3. executeUpdate envía la fila; el id lo pone la base de datos.
    // ---------------------------------------------------------------------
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

    // ---------------------------------------------------------------------
    // [Fase 3] Actualizar (por identificador).
    // 1. Prepara el UPDATE y reutiliza asignarParametros para los ? 1 a 8.
    // 2. El ? 9 es el id de la excursión que se modifica.
    // 3. executeUpdate devuelve cuántas filas cambió: si es 0, ese id no
    //    existe y se informa con PersistenciaException.
    // ---------------------------------------------------------------------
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
            throw new PersistenciaException("No se pudo eliminar la excursión con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la excursión con id " + id + ".");
        }
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: convierte la fila actual del ResultSet en un objeto.
    // id_tipo decide la subclase. Cada subclase usa solo sus columnas; las
    // del otro tipo vienen en NULL y no se leen.
    // El id se asigna al final con setId, porque los constructores no lo
    // reciben (vale 0 hasta que la excursión se almacena).
    // ---------------------------------------------------------------------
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

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: llena los ? 1 a 8 de SQL_INSERT y SQL_UPDATE.
    // ? 1 = id_tipo, ? 2 = codigo, ? 3 = participantes, ? 4 = distancia_km,
    // ? 5 = desnivel_metros, ? 6 = guia_bilingue, ? 7 = seguro_incluido,
    // ? 8 = duracion_horas.
    // Las columnas que no corresponden al tipo se envían como NULL con
    // setNull, para respetar el esquema (cada fila usa solo sus columnas).
    // ---------------------------------------------------------------------
    private void asignarParametros(PreparedStatement ps, Excursion excursion) throws SQLException {
        // Datos comunes a todas las excursiones.
        ps.setString(2, excursion.getCodigo());
        ps.setInt(3, excursion.getParticipantes());
        ps.setDouble(4, excursion.getDistanciaKm());
        if (excursion instanceof Trekking trekking) {
            // Trekking: usa desnivel, guía y seguro; duración va en NULL.
            ps.setInt(1, TIPO_TREKKING);
            ps.setDouble(5, trekking.getDesnivelMetros());
            ps.setBoolean(6, trekking.isGuiaBilingue());
            ps.setBoolean(7, trekking.isSeguroIncluido());
            ps.setNull(8, Types.DECIMAL);
        } else if (excursion instanceof Kayak kayak) {
            // Kayak: usa duración; los datos del trekking van en NULL.
            ps.setInt(1, TIPO_KAYAK);
            ps.setNull(5, Types.DECIMAL);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setDouble(8, kayak.getDuracionHoras());
        }
    }
}
