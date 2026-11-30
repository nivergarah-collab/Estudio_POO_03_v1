package cl.duoc.peliculas.dao;

import cl.duoc.peliculas.model.Funcion;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
 */
public interface FuncionDAO {

    /**
     * @return todas las funciones almacenadas, cada una como objeto de su tipo
     *         (FuncionRegular o FuncionPopular), con todos sus datos y su identificador.
     */
    List<Funcion> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda una función nueva con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Funcion funcion) throws PersistenciaException;

    /**
     * Modifica todos los datos de la función que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(Funcion funcion) throws PersistenciaException;

    /**
     * Elimina la función con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;
}
