package finanzasestudiantes;

public class Gasto extends Transaccion {

    public Gasto(int id, double monto, String descripcion, Categoria categoria) {
        super(id, monto, descripcion, categoria);
    }

    @Override
    public String getTipo() {
        return "GASTO";
    }

    @Override
    public double getImpacto() {
        return -getMonto();
    }
}
