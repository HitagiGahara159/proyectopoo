package finanzasestudiantes.web;

import finanzasestudiantes.Categoria;
import finanzasestudiantes.Estudiante;
import finanzasestudiantes.MetaAhorro;
import finanzasestudiantes.Presupuesto;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reglas de la pantalla (antes dentro de FrmFinanzas): leer datos, validarlos y
 * llamar a las clases del negocio. No usa Spring, por eso se puede probar sola.
 * Los errores se avisan con IllegalArgumentException y un mensaje para el usuario.
 */
public final class ServicioFinanzas {

    public static final List<String> CATEGORIAS = List.of(
            "Alimentacion", "Transporte", "Materiales de estudio",
            "Ocio", "Mesada / Trabajo", "Otros");

    private ServicioFinanzas() { }

    public static Estudiante crearEstudiante(String nombre, String correo, String codigo, String carrera) {
        nombre = limpiar(nombre);
        correo = limpiar(correo);
        codigo = limpiar(codigo);
        carrera = limpiar(carrera);
        if (nombre.isEmpty() || correo.isEmpty() || codigo.isEmpty() || carrera.isEmpty()) {
            throw new IllegalArgumentException("Por favor, completa todos los campos para continuar.");
        }
        if (!nombre.matches("[\\p{L} ]+")) {
            throw new IllegalArgumentException("El nombre solo debe contener letras.");
        }
        return new Estudiante(nombre, correo, codigo, carrera);
    }

    public static void registrarIngreso(Estudiante e, String monto, String descripcion, String categoria) {
        double m = leerNumero(monto, "el monto");
        e.getCuenta().registrarIngreso(m, leerDescripcion(descripcion), leerCategoria(categoria));
    }

    /** Devuelve un texto de alerta si el gasto excede el presupuesto, o null si todo esta bien. */
    public static String registrarGasto(Estudiante e, String monto, String descripcion, String categoria) {
        double m = leerNumero(monto, "el monto");
        Categoria cat = leerCategoria(categoria);
        boolean ok = e.getCuenta().registrarGasto(m, leerDescripcion(descripcion), cat);
        if (!ok) {
            throw new IllegalArgumentException("Saldo insuficiente para este gasto.");
        }
        return alertaPresupuesto(e, cat);
    }

    public static void definirPresupuesto(Estudiante e, String categoria, String limite) {
        double l = leerNumero(limite, "el límite");
        e.agregarPresupuesto(new Presupuesto(leerCategoria(categoria), l));
    }

    public static void crearMeta(Estudiante e, String nombre, String objetivo) {
        String n = limpiar(nombre);
        if (n.isEmpty()) {
            throw new IllegalArgumentException("Ingresa un nombre para la meta.");
        }
        double o = leerNumero(objetivo, "el monto objetivo");
        e.agregarMeta(new MetaAhorro(n, o));
    }

    /** Devuelve el mensaje de exito (o felicitacion si la meta se cumplio). */
    public static String aportarAMeta(Estudiante e, String indice, String monto) {
        if (e.getMetas().estaVacio()) {
            throw new IllegalArgumentException("Primero crea o selecciona una meta.");
        }
        int idx;
        try {
            idx = Integer.parseInt(limpiar(indice));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Primero crea o selecciona una meta.");
        }
        if (idx < 0 || idx >= e.getMetas().tamano()) {
            throw new IllegalArgumentException("Primero crea o selecciona una meta.");
        }
        MetaAhorro meta = e.getMetas().obtenerPorIndice(idx);
        double m = leerNumero(monto, "el monto a aportar");
        if (!e.aportarAMeta(meta, m)) {
            throw new IllegalArgumentException("Saldo insuficiente para aportar.");
        }
        return meta.estaCumplida() ? "¡Felicidades, cumpliste tu meta!" : "Aporte registrado con éxito.";
    }

    public static String alertaPresupuesto(Estudiante e, Categoria cat) {
        double gastado = e.getCuenta().getGastadoEn(cat);
        for (Presupuesto p : e.getPresupuestos().obtenerTodos()) {
            if (p.getCategoria().getNombre().equals(cat.getNombre()) && p.estaExcedido(gastado)) {
                return String.format(Locale.US, "ALERTA: Superaste tu presupuesto de %s (Límite: S/ %.2f)",
                        cat.getNombre(), p.getLimite());
            }
        }
        return null;
    }

    public static List<FilaPresupuesto> filasPresupuestos(Estudiante e) {
        List<FilaPresupuesto> filas = new ArrayList<>();
        for (Presupuesto p : e.getPresupuestos().obtenerTodos()) {
            double gastado = e.getCuenta().getGastadoEn(p.getCategoria());
            filas.add(new FilaPresupuesto(p.getCategoria().getNombre(), gastado,
                    p.getLimite(), p.estaExcedido(gastado)));
        }
        return filas;
    }

    // ------------------------------------------------------------ ayudas privadas

    private static String limpiar(String s) {
        return s == null ? "" : s.trim();
    }

    private static double leerNumero(String texto, String que) {
        try {
            double v = Double.parseDouble(limpiar(texto).replace(',', '.'));
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingresa un número válido en " + que + ".");
        }
    }

    private static String leerDescripcion(String d) {
        String t = limpiar(d);
        if (t.isEmpty()) {
            throw new IllegalArgumentException("Ingresa una descripción.");
        }
        return t;
    }

    private static Categoria leerCategoria(String nombre) {
        if (nombre == null || !CATEGORIAS.contains(nombre)) {
            throw new IllegalArgumentException("Elige una categoría válida.");
        }
        return new Categoria(nombre);
    }
}
