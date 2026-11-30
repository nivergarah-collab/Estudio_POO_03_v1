package cl.duoc.capacitacion.model;

/**
 * Curso certificado: participa en el proceso de emisión de diplomas.
 * <p>
 * Costo: base de $85.000; si la evaluación final no está al día, se incrementa en un 20%.
 * El diploma no se indica en el constructor: un curso nuevo parte sin diploma y
 * se registra con emitirDiploma().
 */
public class CursoCertificado extends Curso implements ConDiploma {

    public static final String TIPO = "Certificado";
    private static final double COSTO_BASE = 85000;
    private static final double RECARGO = 0.20;

    private String entidadCertificadora;
    private boolean evaluacionAlDia;
    private boolean diplomaEmitido;

    public CursoCertificado(String codigo, int duracionHoras, int cupoMaximo,
                            String entidadCertificadora, boolean evaluacionAlDia) {
        super(codigo, duracionHoras, cupoMaximo);
        setEntidadCertificadora(entidadCertificadora);
        this.evaluacionAlDia = evaluacionAlDia;
        this.diplomaEmitido = false;
    }

    public String getEntidadCertificadora() {
        return entidadCertificadora;
    }

    public void setEntidadCertificadora(String entidadCertificadora) {
        if (entidadCertificadora == null || entidadCertificadora.isBlank()) {
            throw new IllegalArgumentException("La entidad certificadora no puede estar vacía.");
        }
        this.entidadCertificadora = entidadCertificadora.trim();
    }

    public boolean isEvaluacionAlDia() {
        return evaluacionAlDia;
    }

    public void setEvaluacionAlDia(boolean evaluacionAlDia) {
        this.evaluacionAlDia = evaluacionAlDia;
    }

    @Override
    public boolean tieneDiplomaEmitido() {
        return diplomaEmitido;
    }

    @Override
    public void emitirDiploma() {
        this.diplomaEmitido = true;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        double costo = COSTO_BASE;
        if (!evaluacionAlDia) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
