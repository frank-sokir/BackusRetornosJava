package pe.backus.retornos.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.backus.retornos.dao.CatalogoDAO;
import pe.backus.retornos.model.*;
import pe.backus.retornos.service.InventarioService;

/** Controlador MVC: recibe peticiones HTTP, delega en la capa de aplicación y elige la vista. No contiene SQL. */
@Controller
public class InventarioController {
    private final InventarioService servicio;
    private final CatalogoDAO catalogoDAO;

    public InventarioController(InventarioService servicio, CatalogoDAO catalogoDAO) {
        this.servicio = servicio;
        this.catalogoDAO = catalogoDAO;
    }

    private Usuario usuario(HttpSession s) { return (Usuario) s.getAttribute("usuario"); }
    private int centro(HttpSession s) { return (Integer) s.getAttribute("idCentro"); }

    @GetMapping("/")
    public String dashboard(HttpSession s, Model model) {
        int idCentro = centro(s);
        model.addAttribute("existencias", servicio.consultarExistencias(idCentro));
        model.addAttribute("alertas", servicio.consultarAlertas(idCentro));
        model.addAttribute("recepciones", servicio.recepcionesRecientes(idCentro));
        model.addAttribute("centros", catalogoDAO.listarCentros());
        model.addAttribute("transportistas", catalogoDAO.listarTransportistas());
        model.addAttribute("articulos", catalogoDAO.listarArticulos());
        model.addAttribute("idCentro", idCentro);
        return "dashboard";
    }

    @PostMapping("/centro")
    public String cambiarCentro(@RequestParam int idCentro, HttpSession s) {
        if (usuario(s).tieneRol("Supervisor", "Administrador")) s.setAttribute("idCentro", idCentro);
        return "redirect:/";
    }

    @PostMapping("/recepcion")
    public String registrarRecepcion(@ModelAttribute Recepcion r, HttpSession s, RedirectAttributes ra) {
        Usuario u = usuario(s);
        if (!u.tieneRol("Recepcionista", "Supervisor", "Administrador")) return denegar(ra);
        r.setIdCentro(centro(s));
        r.setIdUsuarioResponsable(u.getIdUsuario());
        try {
            String numero = servicio.registrarRecepcion(r);
            ra.addFlashAttribute("mensaje", "Recepción " + numero + " confirmada. Stock y alertas actualizados.");
            ra.addFlashAttribute("ultimaRecepcion", numero);
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/#recepcion";
    }

    @PostMapping("/despacho")
    public String registrarDespacho(@ModelAttribute Despacho d, HttpSession s, RedirectAttributes ra) {
        Usuario u = usuario(s);
        if (!u.tieneRol("Operario", "Supervisor", "Administrador")) return denegar(ra);
        d.setIdCentro(centro(s));
        d.setIdUsuarioResponsable(u.getIdUsuario());
        try {
            ra.addFlashAttribute("mensaje", "Despacho " + servicio.registrarDespacho(d) + " confirmado.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/#despacho";
    }

    @PostMapping("/umbrales")
    public String umbrales(@RequestParam int idArticulo, @RequestParam int critico, @RequestParam int preventivo,
                           HttpSession s, RedirectAttributes ra) {
        if (!usuario(s).tieneRol("Supervisor", "Administrador")) return denegar(ra);
        try {
            servicio.configurarUmbrales(centro(s), idArticulo, critico, preventivo);
            ra.addFlashAttribute("mensaje", "Umbrales actualizados y alertas reevaluadas.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/#umbrales";
    }

    /** CU05: constancia imprimible (el navegador permite guardarla como PDF). */
    @GetMapping("/constancia/{numero}")
    public String constancia(@PathVariable String numero, Model model, RedirectAttributes ra) {
        var rec = servicio.buscarRecepcion(numero);
        if (rec == null) {
            ra.addFlashAttribute("error", "La recepción " + numero + " no existe.");
            return "redirect:/";
        }
        model.addAttribute("rec", rec);
        model.addAttribute("numero", numero);
        return "constancia";
    }

    private String denegar(RedirectAttributes ra) {
        ra.addFlashAttribute("error", "Su rol no tiene permiso para esta operación.");
        return "redirect:/";
    }
}
