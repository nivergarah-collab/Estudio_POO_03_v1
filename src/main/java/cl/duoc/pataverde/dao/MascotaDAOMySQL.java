package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.model.Mascota;

import java.util.List;

public class MascotaDAOMySQL implements MascotaDAO {

    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
}
