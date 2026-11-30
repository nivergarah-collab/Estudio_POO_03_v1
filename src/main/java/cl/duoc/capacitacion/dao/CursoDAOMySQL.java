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

public class CursoDAOMySQL implements CursoDAO {

    // Tipos de la tabla tipo_curso
    private static final int TIPO_CERTIFICADO = 1;
    private static final int TIPO_LIBRE = 2;

    // Sentencias SQL
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, duracion_horas, cupo_maximo, entidad_certificadora, "
            + "evaluacion_al_dia, diploma_emitido, inscritos FROM curso ORDER BY id";

    private static final String SQL_INSERT =
            "INSERT INTO curso (id_tipo, codigo, duracion_horas, cupo_maximo, entidad_certificadora, "
            + "evaluacion_al_dia, diploma_emitido, inscritos) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE curso SET id_tipo = ?, codigo = ?, duracion_horas = ?, cupo_maximo = ?, "
            + "entidad_certificadora = ?, evaluacion_al_dia = ?, diploma_emitido = ?, inscritos = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM curso WHERE id = ?";

    // Obtener todos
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
            throw new PersistenciaException("No se pudieron obtener los cursos de la base de datos.", e);
        }
        return cursos;
    }

    // Insertar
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

    // Actualizar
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

    // Eliminar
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

    // Apoyo: fila -> objeto
    private Curso crearCurso(ResultSet rs) throws SQLException {
        Curso curso;
        if (rs.getInt("id_tipo") == TIPO_CERTIFICADO) {
            CursoCertificado certificado = new CursoCertificado(
                    rs.getString("codigo"),
                    rs.getInt("duracion_horas"),
                    rs.getInt("cupo_maximo"),
                    rs.getString("entidad_certificadora"),
                    rs.getBoolean("evaluacion_al_dia"));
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

    // Apoyo: objeto -> parámetros 1 a 8 (insertar y actualizar)
    private void asignarParametros(PreparedStatement ps, Curso curso) throws SQLException {
        ps.setString(2, curso.getCodigo());
        ps.setInt(3, curso.getDuracionHoras());
        ps.setInt(4, curso.getCupoMaximo());
        if (curso instanceof CursoCertificado certificado) {
            ps.setInt(1, TIPO_CERTIFICADO);
            ps.setString(5, certificado.getEntidadCertificadora());
            ps.setBoolean(6, certificado.isEvaluacionAlDia());
            ps.setBoolean(7, certificado.tieneDiplomaEmitido());
            ps.setNull(8, Types.INTEGER);
        } else if (curso instanceof CursoLibre libre) {
            ps.setInt(1, TIPO_LIBRE);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setInt(8, libre.getInscritos());
        }
    }
}
