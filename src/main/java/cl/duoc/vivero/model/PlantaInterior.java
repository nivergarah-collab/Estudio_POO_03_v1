package cl.duoc.vivero.model;

/**
 * Planta de interior.
 * <p>
 * Precio unitario base de $8.000; si el volumen de la maceta supera los 5 litros, se incrementa en un 25%.
 */
public class PlantaInterior extends Planta {

    public static final String TIPO = "Interior";
    private static final int PRECIO_BASE = 8000;
    private static final int RECARGO = 25;
    private static final double LITROS_MACETA_GRANDE = 5.0;

    private double volumenMacetaLitros;

    public PlantaInterior(String nombre, int alturaCm, int cantidad, double volumenMacetaLitros) {
        super(nombre, alturaCm, cantidad);
        setVolumenMacetaLitros(volumenMacetaLitros);
    }

    public double getVolumenMacetaLitros() {
        return volumenMacetaLitros;
    }

    public void setVolumenMacetaLitros(double volumenMacetaLitros) {
        if (volumenMacetaLitros <= 0) {
            throw new IllegalArgumentException("El volumen de la maceta debe ser mayor que cero.");
        }
        this.volumenMacetaLitros = volumenMacetaLitros;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecio() {
        if (volumenMacetaLitros > LITROS_MACETA_GRANDE) {
            return PRECIO_BASE + PRECIO_BASE * RECARGO / 100;
        }
        return PRECIO_BASE;
    }
}
