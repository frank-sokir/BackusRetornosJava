package pe.backus.retornos.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pe.backus.retornos.model.NegocioException;
import pe.backus.retornos.service.ReporteService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/** Controlador MVC de CU10 Generar reporte. */
@Controller
public class ReporteController {
    private final ReporteService servicio;
    public ReporteController(ReporteService servicio) { this.servicio = servicio; }

    @GetMapping("/reportes")
    public String ver(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                      HttpSession s, Model model) {
        LocalDate h = hasta == null ? LocalDate.now() : hasta;
        LocalDate d = desde == null ? h.minusDays(30) : desde;
        model.addAttribute("desde", d);
        model.addAttribute("hasta", h);
        try {
            model.addAttribute("filas", servicio.movimientos((Integer) s.getAttribute("idCentro"), d, h));
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("filas", List.of());
        }
        return "reportes";
    }

    @GetMapping("/reportes/csv")
    public ResponseEntity<byte[]> csv(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                      HttpSession s) {
        String csv = servicio.aCsv(servicio.movimientos((Integer) s.getAttribute("idCentro"), desde, hasta));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_movimientos_" + desde + "_" + hasta + ".csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
