package com.manoamano.mano_a_mano.soporte;

import com.manoamano.mano_a_mano.usuarios.security.UsuarioDetalle;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SoporteController {

    private final SoporteService soporte;

    public SoporteController(SoporteService soporte) {
        this.soporte = soporte;
    }

    @GetMapping("/soporte")
    public String ver(@AuthenticationPrincipal UsuarioDetalle detalle, Model model) {
        String rol = detalle.getUsuario().getRol().getNombre();
        if (rol.equals("ADMINISTRADOR")) {
            return "redirect:/admin/tickets";
        }
        model.addAttribute("tickets", soporte.misTickets(detalle.getUsuario().getId()));
        model.addAttribute("volver", rol.equals("TECNICO") ? "/tecnico/inicio" : "/cliente/inicio");
        return "soporte/mis-tickets";
    }

    @PostMapping("/soporte")
    public String crear(@RequestParam Long servicioId, @RequestParam String asunto,
                        @RequestParam String descripcion,
                        @AuthenticationPrincipal UsuarioDetalle detalle, RedirectAttributes flash) {
        try {
            var ticket = soporte.crear(servicioId, detalle.getUsuario(), asunto, descripcion);
            flash.addFlashAttribute("mensaje", "Ticket #" + ticket.getId() + " creado");
        } catch (IllegalStateException | AccessDeniedException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/soporte";
    }

    @GetMapping("/admin/tickets")
    public String admin(Model model) {
        var lista = soporte.todos();
        model.addAttribute("tickets", lista);
        model.addAttribute("nombres", soporte.nombres(lista));
        return "soporte/admin-tickets";
    }

    @PostMapping("/admin/tickets/{id}/resolver")
    public String resolver(@PathVariable Long id, @RequestParam String respuesta,
                           @RequestParam String decisionPago,
                           @AuthenticationPrincipal UsuarioDetalle detalle, RedirectAttributes flash) {
        try {
            soporte.resolver(id, respuesta, decisionPago, detalle.getUsuario());
            flash.addFlashAttribute("mensaje", "Ticket #" + id + " resuelto");
        } catch (IllegalStateException e) {
            flash.addFlashAttribute("error", e.getMessage());
        } catch (ResponseStatusException e) {
            flash.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/admin/tickets";
    }
}
