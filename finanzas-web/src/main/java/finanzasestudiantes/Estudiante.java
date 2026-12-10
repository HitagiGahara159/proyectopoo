package finanzasestudiantes;

public class Estudiante extends Persona implements Reportable {

    private static final Categoria CATEGORIA_AHORRO = new Categoria("Ahorro");

    private final String codigo;
    private final String carrera;
    private final Cuenta cuenta;

    private final GestorGenerico<MetaAhorro> metas = new GestorGenerico<>();
    private final GestorGenerico<Presupuesto> presupuestos = new GestorGenerico<>();

    public Estudiante(String nombre, String correo, String codigo, String carrera) {
        super(nombre, correo);
        this.codigo = codigo;
        this.carrera = carrera;
        this.cuenta = new Cuenta();
    }

    @Override
    public String getRol() {
        return "Estudiante";
    }

    public void agregarMeta(MetaAhorro meta) {
        metas.agregar(meta);
    }

    public void agregarPresupuesto(Presupuesto presupuesto) {
        presupuestos.agregar(presupuesto);
    }

    public boolean aportarAMeta(MetaAhorro meta, double monto) {
        if (meta.estaCumplida()) {
            throw new IllegalArgumentException("La meta ya esta cumplida");
        }
        if (monto > meta.getFaltante()) {
            throw new IllegalArgumentException(
                    String.format("Solo faltan S/ %.2f para cumplir la meta", meta.getFaltante()));
        }
        String detalle = "Aporte a meta: " + meta.getNombre();
        if (!cuenta.registrarGasto(monto, detalle, CATEGORIA_AHORRO)) {
            return false;
        }
        meta.aportar(monto);
        return true;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getCarrera() {
        return carrera;
    }

    public Cuenta getCuenta() {
        return cuenta;
    }

    public GestorGenerico<MetaAhorro> getMetas() {
        return metas;
    }

    public GestorGenerico<Presupuesto> getPresupuestos() {
        return presupuestos;
    }

    @Override
    public String generarResumen() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RESUMEN FINANCIERO ===\n");
        sb.append(getNombre()).append(" (").append(codigo).append(") - ")
                .append(carrera).append("\n");
        sb.append(String.format("Saldo actual: S/ %.2f%n", cuenta.getSaldo()));

        sb.append("--- Presupuestos ---\n");
        for (Presupuesto p : presupuestos.obtenerTodos()) {
            double gastado = cuenta.getGastadoEn(p.getCategoria());
            String estado = p.estaExcedido(gastado) ? "EXCEDIDO" : "OK";
            sb.append(String.format("%s: gastado S/ %.2f de S/ %.2f [%s]%n",
                    p.getCategoria(), gastado, p.getLimite(), estado));
        }

        sb.append("--- Metas de ahorro ---\n");
        for (MetaAhorro m : metas.obtenerTodos()) {
            sb.append(String.format("%s: S/ %.2f de S/ %.2f (%.0f%%)%n",
                    m.getNombre(), m.getMontoAhorrado(),
                    m.getMontoObjetivo(), m.getProgreso()));
        }
        return sb.toString();
    }
}