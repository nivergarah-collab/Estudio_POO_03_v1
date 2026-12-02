package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.conexion.ConexionBD;
import cl.duoc.pataverde.model.Gato;
import cl.duoc.pataverde.model.Mascota;
import cl.duoc.pataverde.model.Perro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de MascotaDAO sobre MySQL (tabla mascota).
 * <p>
 * Orden en que se construyó esta clase:
 * <ol>
 *   <li>Fase 1: esqueleto. La clase implementa MascotaDAO y sus cuatro métodos
 *       solo lanzan PersistenciaException("Operación no implementada"). Así el
 *       proyecto compila y MainController ya puede usarla.</li>
 *   <li>Fase 2: constantes de tipo, SQL_SELECT y SQL_INSERT, los dos métodos de
 *       apoyo (crearMascota y asignarParametros) y las operaciones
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
public class MascotaDAOMySQL implements MascotaDAO {

    // ---------------------------------------------------------------------
    // [Fase 2] Tipos de la tabla tipo_mascota.
    // El script inserta 1 = Perro y 2 = Gato. La columna id_tipo de la tabla
    // mascota es una clave foránea a esos valores, así que solo pueden
    // guardarse estos dos números.
    // ---------------------------------------------------------------------
    private static final int TIPO_PERRO = 1;
    private static final int TIPO_GATO = 2;

    // ---------------------------------------------------------------------
    // Sentencias SQL. Se escriben una vez como constantes para no repetirlas.
    // El orden de las columnas en INSERT y UPDATE es el mismo a propósito:
    // así asignarParametros llena los ? del 1 al 8 en ambas sentencias.
    // ---------------------------------------------------------------------

    // [Fase 2] Lee todas las filas. ORDER BY id deja la tabla en orden de registro.
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, nombre, edad, peso, raza, vacunado, disponible_adopcion, "
            + "vive_exterior FROM mascota ORDER BY id";

    // [Fase 2] El id no se envía: lo genera la base de datos (AUTO_INCREMENT).
    private static final String SQL_INSERT =
            "INSERT INTO mascota (id_tipo, nombre, edad, peso, raza, vacunado, "
            + "disponible_adopcion, vive_exterior) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    // [Fase 3] Mismas 8 columnas que el INSERT; el id va al final, en el ? número 9.
    private static final String SQL_UPDATE =
            "UPDATE mascota SET id_tipo = ?, nombre = ?, edad = ?, peso = ?, raza = ?, "
            + "vacunado = ?, disponible_adopcion = ?, vive_exterior = ? "
            + "WHERE id = ?";

    // [Fase 3] Elimina por identificador.
    private static final String SQL_DELETE = "DELETE FROM mascota WHERE id = ?";

    // ---------------------------------------------------------------------
    // [Fase 2] Obtener todas.
    // 1. Abre conexión, prepara el SELECT y lo ejecuta (los tres en el try).
    // 2. Recorre el ResultSet: cada fila se convierte en Perro o Gato.
    // 3. Si la tabla está vacía, devuelve una lista vacía (no es un error).
    // ---------------------------------------------------------------------
    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mascotas.add(crearMascota(rs));
            }
        } catch (SQLException e) {
            // Sin conexión o error de SQL: la ventana muestra este mensaje.
            throw new PersistenciaException("No se pudieron obtener las mascotas de la base de datos.", e);
        }
        return mascotas;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Insertar.
    // 1. Prepara el INSERT.
    // 2. asignarParametros llena los ? 1 a 8 según el tipo
    //    (los datos propios de Perro o de Gato).
    // 3. executeUpdate envía la fila; el id lo pone la base de datos.
    // ---------------------------------------------------------------------
    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, mascota);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la mascota " + mascota.getNombre() + ".", e);
        }
    }

    // ---------------------------------------------------------------------
    // [Fase 3] Actualizar (por identificador).
    // 1. Prepara el UPDATE y reutiliza asignarParametros para los ? 1 a 8.
    // 2. El ? 9 es el id de la mascota que se modifica.
    // 3. executeUpdate devuelve cuántas filas cambió: si es 0, ese id no
    //    existe y se informa con PersistenciaException.
    // ---------------------------------------------------------------------
    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, mascota);
            ps.setInt(9, mascota.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la mascota " + mascota.getNombre() + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo actualizar: no existe la mascota con id " + mascota.getId() + ".");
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
            throw new PersistenciaException("No se pudo eliminar la mascota con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe la mascota con id " + id + ".");
        }
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: convierte la fila actual del ResultSet en un objeto.
    // id_tipo decide la subclase. Cada subclase usa solo sus columnas; las
    // del otro tipo vienen en NULL y no se leen.
    // Los constructores de Perro y Gato reciben todos sus datos, pero no el
    // id: se asigna al final con setId, porque vale 0 hasta que se almacena
    // (sin él, editar y eliminar no encontrarían la fila).
    // ---------------------------------------------------------------------
    private Mascota crearMascota(ResultSet rs) throws SQLException {
        Mascota mascota;
        if (rs.getInt("id_tipo") == TIPO_PERRO) {
            mascota = new Perro(
                    rs.getString("nombre"),
                    rs.getInt("edad"),
                    rs.getDouble("peso"),
                    rs.getString("raza"),
                    rs.getBoolean("vacunado"),
                    rs.getBoolean("disponible_adopcion"));
        } else {
            mascota = new Gato(
                    rs.getString("nombre"),
                    rs.getInt("edad"),
                    rs.getDouble("peso"),
                    rs.getBoolean("vive_exterior"));
        }
        mascota.setId(rs.getInt("id"));
        return mascota;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: llena los ? 1 a 8 de SQL_INSERT y SQL_UPDATE.
    // ? 1 = id_tipo, ? 2 = nombre, ? 3 = edad, ? 4 = peso, ? 5 = raza,
    // ? 6 = vacunado, ? 7 = disponible_adopcion, ? 8 = vive_exterior
    // Las columnas que no corresponden al tipo se envían como NULL con
    // setNull, para respetar el esquema (cada fila usa solo sus columnas).
    // ---------------------------------------------------------------------
    private void asignarParametros(PreparedStatement ps, Mascota mascota) throws SQLException {
        // Datos comunes.
        ps.setString(2, mascota.getNombre());
        ps.setInt(3, mascota.getEdad());
        ps.setDouble(4, mascota.getPeso());
        if (mascota instanceof Perro perro) {
            // Perro: usa raza, vacunado y disponible_adopcion; vive_exterior va en NULL.
            ps.setInt(1, TIPO_PERRO);
            ps.setString(5, perro.getRaza());
            ps.setBoolean(6, perro.isVacunado());
            ps.setBoolean(7, perro.isDisponibleAdopcion());
            ps.setNull(8, Types.BOOLEAN);
        } else if (mascota instanceof Gato gato) {
            // Gato: usa vive_exterior; las columnas de perro van en NULL.
            ps.setInt(1, TIPO_GATO);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setBoolean(8, gato.isViveExterior());
        }
    }
}
