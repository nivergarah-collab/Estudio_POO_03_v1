package cl.duoc.peliculas.model;

/**
 * Contrato de las funciones cuyas entradas pueden reembolsarse.
 * El estado no tiene método set: se registra con marcarReembolsada().
 */
public interface Reembolsable {

    /** @return true si las entradas ya fueron reembolsadas. */
    boolean estaReembolsada();

    /** Registra que las entradas fueron reembolsadas. */
    void marcarReembolsada();
}
