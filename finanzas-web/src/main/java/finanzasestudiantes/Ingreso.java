package finanzasestudiantes;

public class Ingreso extends Transaccion {

    public Ingreso(int id, double monto, String descripcion, Categoria categoria) {
        super(id, monto, descripcion, categoria);
    }

    @Override
    public String getTipo() {
        return "INGRESO";
    }

    @Override
    public double getImpacto() {
        return getMonto();
    }
}
