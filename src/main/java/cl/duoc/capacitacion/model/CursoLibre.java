package cl.duoc.capacitacion.model;

/**
 * Curso libre.
 * <p>
 * Costo: base de $45.000; si los inscritos superan 20, se incrementa en un 10%.
 */
public class CursoLibre extends Curso {

    public static final String TIPO = "Libre";
    private static final double COSTO_BASE = 45000;
    private static final double RECARGO = 0.10;
    private static final int LIMITE_INSCRITOS = 20;

    private int inscritos;

    public CursoLibre(String codigo, int duracionHoras, int cupoMaximo, int inscritos) {
        super(codigo, duracionHoras, cupoMaximo);
        setInscritos(inscritos);
    }

    public int getInscritos() {
        return inscritos;
    }

    public void setInscritos(int inscritos) {
        if (inscritos < 0) {
            throw new IllegalArgumentException("Los inscritos no pueden ser negativos.");
        }
        this.inscritos = inscritos;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        double costo = COSTO_BASE;
        if (inscritos > LIMITE_INSCRITOS) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
