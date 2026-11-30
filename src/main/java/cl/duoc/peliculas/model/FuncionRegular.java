package cl.duoc.peliculas.model;

/**
 * Función regular.
 * <p>
 * Precio de la entrada: base de $6.500; si la función es en 3D, se incrementa en un 20%.
 */
public class FuncionRegular extends Funcion {

    public static final String TIPO = "Función regular";
    private static final int PRECIO_BASE = 6500;
    private static final int RECARGO_3D = 20;

    private String sala;
    private boolean es3D;

    public FuncionRegular(String pelicula, int duracionMin, int entradas, String sala, boolean es3D) {
        super(pelicula, duracionMin, entradas);
        setSala(sala);
        setEs3D(es3D);
    }

    public String getSala() {
        return sala;
    }

    public void setSala(String sala) {
        if (sala == null || sala.isBlank()) {
            throw new IllegalArgumentException("La sala no puede estar vacía.");
        }
        this.sala = sala.trim();
    }

    public boolean isEs3D() {
        return es3D;
    }

    public void setEs3D(boolean es3D) {
        this.es3D = es3D;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecioEntrada() {
        if (es3D) {
            return PRECIO_BASE + PRECIO_BASE * RECARGO_3D / 100;
        }
        return PRECIO_BASE;
    }
}
