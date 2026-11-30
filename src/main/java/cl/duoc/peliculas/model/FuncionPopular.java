package cl.duoc.peliculas.model;

/**
 * Función popular: sus entradas pueden reembolsarse.
 * <p>
 * Precio de la entrada: base de $4.800; si la película lleva 30 días o más en cartelera, se reduce en un 25%.
 * El dato entradas reembolsadas no se indica en el constructor: una función nueva parte sin reembolso y
 * se registra con marcarReembolsada().
 */
public class FuncionPopular extends Funcion implements Reembolsable {

    public static final String TIPO = "Función popular";
    private static final int PRECIO_BASE = 4800;
    private static final int DESCUENTO = 25;
    private static final int DIAS_LARGA_CARTELERA = 30;

    private String distribuidora;
    private int diasEnCartelera;
    private boolean reembolsada;

    public FuncionPopular(String pelicula, int duracionMin, int entradas, String distribuidora, int diasEnCartelera) {
        super(pelicula, duracionMin, entradas);
        setDistribuidora(distribuidora);
        setDiasEnCartelera(diasEnCartelera);
        this.reembolsada = false;
    }

    public String getDistribuidora() {
        return distribuidora;
    }

    public void setDistribuidora(String distribuidora) {
        if (distribuidora == null || distribuidora.isBlank()) {
            throw new IllegalArgumentException("La distribuidora no puede estar vacía.");
        }
        this.distribuidora = distribuidora.trim();
    }

    public int getDiasEnCartelera() {
        return diasEnCartelera;
    }

    public void setDiasEnCartelera(int diasEnCartelera) {
        if (diasEnCartelera < 0 || diasEnCartelera > 365) {
            throw new IllegalArgumentException("Los días en cartelera deben estar entre 0 y 365.");
        }
        this.diasEnCartelera = diasEnCartelera;
    }

    @Override
    public boolean estaReembolsada() {
        return reembolsada;
    }

    @Override
    public void marcarReembolsada() {
        this.reembolsada = true;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecioEntrada() {
        if (diasEnCartelera >= DIAS_LARGA_CARTELERA) {
            return PRECIO_BASE - PRECIO_BASE * DESCUENTO / 100;
        }
        return PRECIO_BASE;
    }
}
