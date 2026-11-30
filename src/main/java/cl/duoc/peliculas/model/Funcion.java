package cl.duoc.peliculas.model;

/**
 * Datos comunes de todas las funciones de la cartelera del cine.
 * <p>
 * El identificador (id) vale 0 mientras la función no ha sido almacenada.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Funcion {

    private int id;
    private String pelicula;
    private int duracionMin;
    private int entradas;

    protected Funcion(String pelicula, int duracionMin, int entradas) {
        setPelicula(pelicula);
        setDuracionMin(duracionMin);
        setEntradas(entradas);
    }

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado al almacenar (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getPelicula() {
        return pelicula;
    }

    public void setPelicula(String pelicula) {
        if (pelicula == null || pelicula.isBlank()) {
            throw new IllegalArgumentException("El nombre de la película no puede estar vacío.");
        }
        this.pelicula = pelicula.trim();
    }

    public int getDuracionMin() {
        return duracionMin;
    }

    public void setDuracionMin(int duracionMin) {
        if (duracionMin < 60 || duracionMin > 240) {
            throw new IllegalArgumentException("La duración debe estar entre 60 y 240 minutos.");
        }
        this.duracionMin = duracionMin;
    }

    public int getEntradas() {
        return entradas;
    }

    public void setEntradas(int entradas) {
        if (entradas < 1 || entradas > 300) {
            throw new IllegalArgumentException("Las entradas vendidas deben estar entre 1 y 300.");
        }
        this.entradas = entradas;
    }

    /** @return tipo: "Función regular" o "Función popular". */
    public abstract String getTipo();

    /** @return precio de la entrada, en pesos. */
    public abstract int calcularPrecioEntrada();
}
