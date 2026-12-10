package finanzasestudiantes.web;

/** Una fila de la tabla "Estado de Presupuestos". */
public class FilaPresupuesto {
    private final String categoria;
    private final double gastado;
    private final double limite;
    private final boolean excedido;

    public FilaPresupuesto(String categoria, double gastado, double limite, boolean excedido) {
        this.categoria = categoria;
        this.gastado = gastado;
        this.limite = limite;
        this.excedido = excedido;
    }

    public String getCategoria() { return categoria; }
    public double getGastado() { return gastado; }
    public double getLimite() { return limite; }
    public boolean isExcedido() { return excedido; }
}
