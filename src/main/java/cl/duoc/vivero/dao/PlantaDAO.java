package cl.duoc.vivero.dao;

import cl.duoc.vivero.model.Planta;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
 */
public interface PlantaDAO {

    /**
     * @return todas las plantas almacenadas, cada una como objeto de su tipo
     *         (PlantaInterior o PlantaExterior), con todos sus datos y su identificador.
     */
    List<Planta> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda una planta nueva con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Planta planta) throws PersistenciaException;

    /**
     * Modifica todos los datos de la planta que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(Planta planta) throws PersistenciaException;

    /**
     * Elimina la planta con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;
}
