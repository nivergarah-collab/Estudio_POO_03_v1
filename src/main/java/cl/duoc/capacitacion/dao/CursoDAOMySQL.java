package cl.duoc.capacitacion.dao;

import cl.duoc.capacitacion.model.Curso;

import java.util.List;

public class CursoDAOMySQL implements CursoDAO {

    @Override
    public List<Curso> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void insertar(Curso curso) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void actualizar(Curso curso) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
}
