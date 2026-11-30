package cl.duoc.capacitacion.dao;

import cl.duoc.capacitacion.model.Curso;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
 */
public interface CursoDAO {

    /**
     * @return todos los cursos almacenados, cada uno como objeto de su tipo
     *         (CursoCertificado o CursoLibre), con todos sus datos y su identificador.
     */
    List<Curso> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un curso nuevo con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Curso curso) throws PersistenciaException;

    /**
     * Modifica todos los datos del curso que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(Curso curso) throws PersistenciaException;

    /**
     * Elimina el curso con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;
}
