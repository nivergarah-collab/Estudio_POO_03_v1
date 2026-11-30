package cl.duoc.carreteras.dao;

import cl.duoc.carreteras.model.Carretera;

import java.util.List;

public class CarreteraDAOMySQL implements CarreteraDAO {

    @Override
    public List<Carretera> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void insertar(Carretera carretera) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void actualizar(Carretera carretera) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
}
