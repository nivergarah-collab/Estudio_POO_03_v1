package cl.duoc.vivero.model;

/**
 * Contrato de las plantas que pueden despacharse a domicilio.
 * El estado no tiene método set: se registra con marcarListaParaDespacho().
 */
public interface Despachable {

    /** @return true si está lista para despacho. */
    boolean estaListaParaDespacho();

    /** Registra que la planta está lista para despacho. */
    void marcarListaParaDespacho();
}
