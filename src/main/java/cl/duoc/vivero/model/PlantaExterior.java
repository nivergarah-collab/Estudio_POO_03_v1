package cl.duoc.vivero.model;

/**
 * Planta de exterior: participa en el despacho a domicilio.
 * <p>
 * Precio unitario base de $5.500; si resiste las heladas, se incrementa en un 20%.
 * El dato lista para despacho no se indica en el constructor: una planta nueva parte sin estar lista y
 * se registra con marcarListaParaDespacho().
 */
public class PlantaExterior extends Planta implements Despachable {

    public static final String TIPO = "Exterior";
    private static final int PRECIO_BASE = 5500;
    private static final int RECARGO = 20;

    private String especie;
    private boolean resistenteHeladas;
    private boolean listaParaDespacho;

    public PlantaExterior(String nombre, int alturaCm, int cantidad, String especie, boolean resistenteHeladas) {
        super(nombre, alturaCm, cantidad);
        setEspecie(especie);
        setResistenteHeladas(resistenteHeladas);
        this.listaParaDespacho = false;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        if (especie == null || especie.isBlank()) {
            throw new IllegalArgumentException("La especie no puede estar vacía.");
        }
        this.especie = especie.trim();
    }

    public boolean isResistenteHeladas() {
        return resistenteHeladas;
    }

    public void setResistenteHeladas(boolean resistenteHeladas) {
        this.resistenteHeladas = resistenteHeladas;
    }

    @Override
    public boolean estaListaParaDespacho() {
        return listaParaDespacho;
    }

    @Override
    public void marcarListaParaDespacho() {
        this.listaParaDespacho = true;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecio() {
        if (resistenteHeladas) {
            return PRECIO_BASE + PRECIO_BASE * RECARGO / 100;
        }
        return PRECIO_BASE;
    }
}
