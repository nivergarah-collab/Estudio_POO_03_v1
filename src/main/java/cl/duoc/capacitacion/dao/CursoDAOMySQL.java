package cl.duoc.capacitacion.dao;

import cl.duoc.capacitacion.conexion.ConexionBD;
import cl.duoc.capacitacion.model.Curso;
import cl.duoc.capacitacion.model.CursoCertificado;
import cl.duoc.capacitacion.model.CursoLibre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de CursoDAO sobre MySQL (tabla curso).
 * <p>
 * Orden en que se construyó esta clase:
 * <ol>
 *   <li>Fase 1: esqueleto. La clase implementa CursoDAO y sus cuatro métodos
 *       solo lanzan PersistenciaException("Operación no implementada"). Así el
 *       proyecto compila y MainController ya puede usarla.</li>
 *   <li>Fase 2: constantes de tipo, SQL_SELECT y SQL_INSERT, los dos métodos de
 *       apoyo (crearCurso y asignarParametros) y las operaciones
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
public class CursoDAOMySQL implements CursoDAO {

    // ---------------------------------------------------------------------
    // [Fase 2] Tipos de la tabla tipo_curso.
    // El script inserta 1 = Certificado y 2 = Libre. La columna id_tipo de la
    // tabla curso es una clave foránea a esos valores, así que solo
    // pueden guardarse estos dos números.
    // ---------------------------------------------------------------------
    private static final int TIPO_CERTIFICADO = 1;
    private static final int TIPO_LIBRE = 2;

    // ---------------------------------------------------------------------
    // Sentencias SQL. Se escriben una vez como constantes para no repetirlas.
    // El orden de las columnas en INSERT y UPDATE es el mismo a propósito:
    // así asignarParametros llena los ? del 1 al 8 en ambas sentencias.
    // ---------------------------------------------------------------------

    // [Fase 2] Lee todas las filas. ORDER BY id deja la tabla en orden de registro.
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, duracion_horas, cupo_maximo, entidad_certificadora, "
            + "evaluacion_al_dia, diploma_emitido, inscritos FROM curso ORDER BY id";

    // [Fase 2] El id no se envía: lo genera la base de datos (AUTO_INCREMENT).
    private static final String SQL_INSERT =
            "INSERT INTO curso (id_tipo, codigo, duracion_horas, cupo_maximo, entidad_certificadora, "
            + "evaluacion_al_dia, diploma_emitido, inscritos) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    // [Fase 3] Mismas 8 columnas que el INSERT; el id va al final, en el ? número 9.
    private static final String SQL_UPDATE =
            "UPDATE curso SET id_tipo = ?, codigo = ?, duracion_horas = ?, cupo_maximo = ?, "
            + "entidad_certificadora = ?, evaluacion_al_dia = ?, diploma_emitido = ?, inscritos = ? "
            + "WHERE id = ?";

    // [Fase 3] Elimina por identificador.
    private static final String SQL_DELETE = "DELETE FROM curso WHERE id = ?";

    // ---------------------------------------------------------------------
    // [Fase 2] Obtener todos.
    // 1. Abre conexión, prepara el SELECT y lo ejecuta (los tres en el try).
    // 2. Recorre el ResultSet: cada fila se convierte en certificado o libre.
    // 3. Si la tabla está vacía, devuelve una lista vacía (no es un error).
    // ---------------------------------------------------------------------
    @Override
    public List<Curso> obtenerTodos() throws PersistenciaException {
        List<Curso> cursos = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cursos.add(crearCurso(rs));
            }
        } catch (SQLException e) {
            // Sin conexión o error de SQL: la ventana muestra este mensaje.
            throw new PersistenciaException("No se pudieron obtener los cursos de la base de datos.", e);
        }
        return cursos;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Insertar.
    // 1. Prepara el INSERT.
    // 2. asignarParametros llena los ? 1 a 8 según el tipo de curso
    //    (incluido el diploma emitido del certificado).
    // 3. executeUpdate envía la fila; el id lo pone la base de datos.
    // ---------------------------------------------------------------------
    @Override
    public void insertar(Curso curso) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, curso);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar el curso " + curso.getCodigo() + ".", e);
        }
    }

    // ---------------------------------------------------------------------
    // [Fase 3] Actualizar (por identificador).
    // 1. Prepara el UPDATE y reutiliza asignarParametros para los ? 1 a 8.
    // 2. El ? 9 es el id del curso que se modifica.
    // 3. executeUpdate devuelve cuántas filas cambió: si es 0, ese id no
    //    existe y se informa con PersistenciaException.
    // ---------------------------------------------------------------------
    @Override
    public void actualizar(Curso curso) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, curso);
            ps.setInt(9, curso.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el curso " + curso.getCodigo() + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo actualizar: no existe el curso con id " + curso.getId() + ".");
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
            throw new PersistenciaException("No se pudo eliminar el curso con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe el curso con id " + id + ".");
        }
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: convierte la fila actual del ResultSet en un objeto.
    // id_tipo decide la subclase. Cada subclase usa solo sus columnas; las
    // del otro tipo vienen en NULL y no se leen.
    // El id se asigna al final con setId, porque los constructores no lo
    // reciben (vale 0 hasta que el curso se almacena).
    // ---------------------------------------------------------------------
    private Curso crearCurso(ResultSet rs) throws SQLException {
        Curso curso;
        if (rs.getInt("id_tipo") == TIPO_CERTIFICADO) {
            CursoCertificado certificado = new CursoCertificado(
                    rs.getString("codigo"),
                    rs.getInt("duracion_horas"),
                    rs.getInt("cupo_maximo"),
                    rs.getString("entidad_certificadora"),
                    rs.getBoolean("evaluacion_al_dia"));
            // El diploma no está en el constructor (todo curso nuevo parte sin
            // diploma): si la fila lo tiene emitido, se registra con emitirDiploma().
            if (rs.getBoolean("diploma_emitido")) {
                certificado.emitirDiploma();
            }
            curso = certificado;
        } else {
            curso = new CursoLibre(
                    rs.getString("codigo"),
                    rs.getInt("duracion_horas"),
                    rs.getInt("cupo_maximo"),
                    rs.getInt("inscritos"));
        }
        curso.setId(rs.getInt("id"));
        return curso;
    }

    // ---------------------------------------------------------------------
    // [Fase 2] Apoyo: llena los ? 1 a 8 de SQL_INSERT y SQL_UPDATE.
    // ? 1 = id_tipo, ? 2 = codigo, ? 3 = duracion_horas, ? 4 = cupo_maximo,
    // ? 5 = entidad_certificadora, ? 6 = evaluacion_al_dia,
    // ? 7 = diploma_emitido, ? 8 = inscritos.
    // Las columnas que no corresponden al tipo se envían como NULL con
    // setNull, para respetar el esquema (cada fila usa solo sus columnas).
    // ---------------------------------------------------------------------
    private void asignarParametros(PreparedStatement ps, Curso curso) throws SQLException {
        // Datos comunes a todos los cursos.
        ps.setString(2, curso.getCodigo());
        ps.setInt(3, curso.getDuracionHoras());
        ps.setInt(4, curso.getCupoMaximo());
        if (curso instanceof CursoCertificado certificado) {
            // Certificado: usa entidad, evaluación y diploma; inscritos va en NULL.
            ps.setInt(1, TIPO_CERTIFICADO);
            ps.setString(5, certificado.getEntidadCertificadora());
            ps.setBoolean(6, certificado.isEvaluacionAlDia());
            ps.setBoolean(7, certificado.tieneDiplomaEmitido());
            ps.setNull(8, Types.INTEGER);
        } else if (curso instanceof CursoLibre libre) {
            // Libre: usa inscritos; los datos del certificado van en NULL.
            ps.setInt(1, TIPO_LIBRE);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setInt(8, libre.getInscritos());
        }
    }
}
