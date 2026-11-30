package cl.duoc.peliculas.dao;

import cl.duoc.peliculas.model.Funcion;

import java.util.List;

public class FuncionDAOMySQL implements FuncionDAO {

    @Override
    public List<Funcion> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void insertar(Funcion funcion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void actualizar(Funcion funcion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
}
