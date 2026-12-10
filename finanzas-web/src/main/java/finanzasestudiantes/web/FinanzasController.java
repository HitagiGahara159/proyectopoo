package finanzasestudiantes.web;

import finanzasestudiantes.Estudiante;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Reemplaza a Main + FrmFinanzas. Cada pestaña de la ventana es ahora una pagina.
 * El Estudiante de cada visitante vive en su sesion HTTP.
 */
@Controller
public class FinanzasController {

    private static final String SESION = "estudiante";

    // ------------------------------------------------------------ acceso

    @GetMapping("/")
    public String inicio(HttpSession sesion) {
        return sesion.getAttribute(SESION) != null ? "redirect:/movimientos" : "login";
    }

    @PostMapping("/acceso")
    public String acceso(@RequestParam String nombre, @RequestParam String correo,
                         @RequestParam String codigo, @RequestParam String carrera,
                         HttpSession sesion, Model modelo) {
        try {
            sesion.setAttribute(SESION, ServicioFinanzas.crearEstudiante(nombre, correo, codigo, carrera));
            return "redirect:/movimientos";
        } catch (IllegalArgumentException ex) {
            modelo.addAttribute("error", ex.getMessage());
            modelo.addAttribute("nombre", nombre);
            modelo.addAttribute("correo", correo);
            modelo.addAttribute("codigo", codigo);
            modelo.addAttribute("carrera", carrera);
            return "login";
        }
    }

    @GetMapping("/salir")
    public String salir(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/";
    }

    // ------------------------------------------------------------ pestaña 1: movimientos

    @GetMapping("/movimientos")
    public String movimientos(HttpSession sesion, Model modelo) {
        Estudiante e = actual(sesion);
        if (e == null) return "redirect:/";
        cabecera(modelo, e);
        modelo.addAttribute("categorias", ServicioFinanzas.CATEGORIAS);
        // reversed() (Java 21): los movimientos mas recientes primero
        modelo.addAttribute("transacciones", e.getCuenta().getTransacciones().reversed());
        return "movimientos";
    }

    @PostMapping("/movimientos/ingreso")
    public String ingreso(@RequestParam String monto, @RequestParam String descripcion,
                          @RequestParam String categoria, HttpSession sesion, RedirectAttributes aviso) {
        Estudiante e = actual(sesion);
        if (e == null) return "redirect:/";
        try {
            ServicioFinanzas.registrarIngreso(e, monto, descripcion, categoria);
            aviso.addFlashAttribute("ok", "Ingreso registrado.");
        } catch (IllegalArgumentException ex) {
            aviso.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/movimientos";
    }

    @PostMapping("/movimientos/gasto")
    public String gasto(@RequestParam String monto, @RequestParam String descripcion,
                        @RequestParam String categoria, HttpSession sesion, RedirectAttributes aviso) {
        Estudiante e = actual(sesion);
        if (e == null) return "redirect:/";
        try {
            String alerta = ServicioFinanzas.registrarGasto(e, monto, descripcion, categoria);
            aviso.addFlashAttribute("ok", "Gasto registrado.");
            if (alerta != null) aviso.addFlashAttribute("alerta", alerta);
        } catch (IllegalArgumentException ex) {
            aviso.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/movimientos";
    }

    // ------------------------------------------------------------ pestaña 2: presupuestos y metas

    @GetMapping("/planificacion")
    public String planificacion(HttpSession sesion, Model modelo) {
        Estudiante e = actual(sesion);
        if (e == null) return "redirect:/";
        cabecera(modelo, e);
        modelo.addAttribute("categorias", ServicioFinanzas.CATEGORIAS);
        modelo.addAttribute("metas", e.getMetas().obtenerTodos());
        return "planificacion";
    }

    @PostMapping("/planificacion/presupuesto")
    public String presupuesto(@RequestParam String categoria, @RequestParam String limite,
                              HttpSession sesion, RedirectAttributes aviso) {
        Estudiante e = actual(sesion);
        if (e == null) return "redirect:/";
        try {
            ServicioFinanzas.definirPresupuesto(e, categoria, limite);
            aviso.addFlashAttribute("ok", "Presupuesto definido correctamente.");
        } catch (IllegalArgumentException ex) {
            aviso.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/planificacion";
    }

    @PostMapping("/planificacion/meta")
    public String meta(@RequestParam String nombre, @RequestParam String objetivo,
                       HttpSession sesion, RedirectAttributes aviso) {
        Estudiante e = actual(sesion);
        if (e == null) return "redirect:/";
        try {
            ServicioFinanzas.crearMeta(e, nombre, objetivo);
            aviso.addFlashAttribute("ok", "Meta creada.");
        } catch (IllegalArgumentException ex) {
            aviso.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/planificacion";
    }

    @PostMapping("/planificacion/aportar")
    public String aportar(@RequestParam String indice, @RequestParam String monto,
                          HttpSession sesion, RedirectAttributes aviso) {
        Estudiante e = actual(sesion);
        if (e == null) return "redirect:/";
        try {
            aviso.addFlashAttribute("ok", ServicioFinanzas.aportarAMeta(e, indice, monto));
        } catch (IllegalArgumentException ex) {
            aviso.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/planificacion";
    }

    // ------------------------------------------------------------ pestaña 3: resumen

    @GetMapping("/resumen")
    public String resumen(HttpSession sesion, Model modelo) {
        Estudiante e = actual(sesion);
        if (e == null) return "redirect:/";
        cabecera(modelo, e);
        modelo.addAttribute("presupuestos", ServicioFinanzas.filasPresupuestos(e));
        modelo.addAttribute("metas", e.getMetas().obtenerTodos());
        return "resumen";
    }

    // ------------------------------------------------------------ ayudas

    private Estudiante actual(HttpSession sesion) {
        return (Estudiante) sesion.getAttribute(SESION);
    }

    /** Datos que usa la barra superior de todas las paginas. */
    private void cabecera(Model modelo, Estudiante e) {
        modelo.addAttribute("estudiante", e);
        modelo.addAttribute("saldo", e.getCuenta().getSaldo());
    }
}
