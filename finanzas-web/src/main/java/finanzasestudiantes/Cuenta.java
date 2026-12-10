package finanzasestudiantes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Cuenta {
    private final List<Transaccion> transacciones = new ArrayList<>();
    private int siguienteId = 1;
    private final IDAOTransaccion dao = new DAOTransaccionImpl();

    public Cuenta() {
        List<Transaccion> guardadas = dao.listar();
        if (guardadas != null && !guardadas.isEmpty()) {
            transacciones.addAll(guardadas);
            for (Transaccion t : guardadas) {
                if (t.getId() >= siguienteId) {
                    siguienteId = t.getId() + 1;
                }
            }
        }
    }

    public void registrarIngreso(double monto, String descripcion, Categoria categoria) {
        Ingreso ingreso = new Ingreso(siguienteId++, monto, descripcion, categoria);
        transacciones.add(ingreso);
        dao.crear(ingreso); 
    }

    public boolean registrarGasto(double monto, String descripcion, Categoria categoria) {
        if (monto > getSaldo()) {
            return false;
        }
        Gasto gasto = new Gasto(siguienteId++, monto, descripcion, categoria);
        transacciones.add(gasto);
        dao.crear(gasto); 
        return true;
    }

    public double getSaldo() {
        double saldo = 0;
        for (Transaccion t : transacciones) {
            saldo += t.getImpacto();   
        }
        return saldo;
    }

    public double getGastadoEn(Categoria categoria) {
        double total = 0;

        Iterator<Transaccion> it = transacciones.iterator();
        while (it.hasNext()) {
            Transaccion t = it.next();
            boolean mismaCategoria =
                    t.getCategoria().getNombre().equals(categoria.getNombre());
            if (t instanceof Gasto && mismaCategoria) {
                total += t.getMonto();
            }
        }
        return total;
    }

    public List<Transaccion> getTransacciones() {
        return Collections.unmodifiableList(transacciones);
    }
}
