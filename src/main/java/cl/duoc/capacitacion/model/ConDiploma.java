package cl.duoc.capacitacion.model;

/**
 * Cursos que participan en el proceso de emisión de diplomas de la empresa.
 */
public interface ConDiploma {

    /** @return true si el diploma del curso fue emitido. */
    boolean tieneDiplomaEmitido();

    /** Registra la emisión del diploma del curso. */
    void emitirDiploma();
}
