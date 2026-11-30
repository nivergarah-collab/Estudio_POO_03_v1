package cl.duoc.vivero.dao;

import cl.duoc.vivero.model.Planta;

import java.util.List;

public class PlantaDAOMySQL implements PlantaDAO {

    @Override
    public List<Planta> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void insertar(Planta planta) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void actualizar(Planta planta) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
}
