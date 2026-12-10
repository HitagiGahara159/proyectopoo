package finanzasestudiantes;

public class MetaAhorro {
    private final String nombre;
    private final double montoObjetivo;
    private double montoAhorrado;

    public MetaAhorro(String nombre, double montoObjetivo) {
        if (montoObjetivo <= 0) {
            throw new IllegalArgumentException("El objetivo debe ser mayor a 0");
        }
        this.nombre = nombre;
        this.montoObjetivo = montoObjetivo;
    }

    public void aportar(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El aporte debe ser mayor a 0");
        }
        montoAhorrado += monto;
    }

    public double getProgreso() {
        return Math.min(100.0, montoAhorrado * 100.0 / montoObjetivo);
    }

    public boolean estaCumplida() {
        return montoAhorrado >= montoObjetivo;
    }
    
    public double getFaltante() {
        return montoObjetivo - montoAhorrado;
    }

    public String getNombre() {
        return nombre;
    }

    public double getMontoObjetivo() {
        return montoObjetivo;
    }

    public double getMontoAhorrado() {
        return montoAhorrado;
    }
}
