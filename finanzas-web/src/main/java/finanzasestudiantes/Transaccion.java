package finanzasestudiantes;

import java.time.LocalDate;

public abstract class Transaccion {
    private final int id;
    private final double monto;
    private final String descripcion;
    private final LocalDate fecha;
    private final Categoria categoria;

    public Transaccion(int id, double monto, String descripcion, Categoria categoria) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        }
        this.id = id;
        this.monto = monto;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.fecha = LocalDate.now();
    }

    public int getId() {
        return id;
    }

    public double getMonto() {
        return monto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public abstract String getTipo();

    /** Positivo si suma al saldo (ingreso), negativo si resta (gasto). */
    public abstract double getImpacto();

    @Override
    public String toString() {
        return String.format("#%d | %s | %-7s | %-21s | S/ %8.2f | %s",
                id, fecha, getTipo(), categoria, monto, descripcion);
    }
}