package cl.duoc.vivero.model;

/**
 * Datos comunes de todas las plantas a la venta en el vivero.
 * <p>
 * El identificador (id) vale 0 mientras la planta no ha sido almacenada.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Planta {

    private int id;
    private String nombre;
    private int alturaCm;
    private int cantidad;

    protected Planta(String nombre, int alturaCm, int cantidad) {
        setNombre(nombre);
        setAlturaCm(alturaCm);
        setCantidad(cantidad);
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public int getAlturaCm() {
        return alturaCm;
    }

    public void setAlturaCm(int alturaCm) {
        if (alturaCm < 1 || alturaCm > 300) {
            throw new IllegalArgumentException("La altura debe estar entre 1 y 300 cm.");
        }
        this.alturaCm = alturaCm;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 500) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 500 unidades.");
        }
        this.cantidad = cantidad;
    }

    /** @return tipo: "Interior" o "Exterior". */
    public abstract String getTipo();

    /** @return precio unitario, en pesos. */
    public abstract int calcularPrecio();
}
