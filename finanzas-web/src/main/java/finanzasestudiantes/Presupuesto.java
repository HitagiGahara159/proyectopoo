package finanzasestudiantes;

public class Presupuesto {
    private final Categoria categoria;
    private final double limite;

    public Presupuesto(Categoria categoria, double limite) {
        if (limite <= 0) {
            throw new IllegalArgumentException("El limite debe ser mayor a 0");
        }
        this.categoria = categoria;
        this.limite = limite;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public double getLimite() {
        return limite;
    }

    public boolean estaExcedido(double gastado) {
        return gastado > limite;
    }

    public double getDisponible(double gastado) {
        return limite - gastado;
    }
}