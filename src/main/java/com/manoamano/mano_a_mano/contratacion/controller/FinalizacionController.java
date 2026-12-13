package com.manoamano.mano_a_mano.contratacion.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.manoamano.mano_a_mano.contratacion.service.FinalizacionService;
import com.manoamano.mano_a_mano.usuarios.security.UsuarioDetalle;

@Controller
public class FinalizacionController {

    private final FinalizacionService finalizacion;

    public FinalizacionController(FinalizacionService finalizacion) {
        this.finalizacion = finalizacion;
    }

    // ---------- Tecnico (/tecnico/** exige rol TECNICO en SecurityConfig) ----------

    @GetMapping("/tecnico/servicios")
    public String trabajos(@AuthenticationPrincipal UsuarioDetalle detalle, Model model) {
        model.addAttribute("trabajos", finalizacion.trabajosDelTecnico(detalle.getUsuario().getId()));
        return "contratacion/tecnico-servicios";
    }

    @PostMapping("/tecnico/servicios/{id}/finalizar")
    public String finalizar(@PathVariable Long id, @AuthenticationPrincipal UsuarioDetalle detalle) {
        finalizacion.finalizar(id, detalle.getUsuario().getId());
        return "redirect:/tecnico/servicios";
    }

    // ---------- Cliente (/cliente/** exige rol CLIENTE en SecurityConfig) ----------

    @PostMapping("/cliente/servicios/{id}/aprobar")
    public String aprobar(@PathVariable Long id, @AuthenticationPrincipal UsuarioDetalle detalle) {
        finalizacion.aprobar(id, detalle.getUsuario().getId());
        return "redirect:/cliente/servicios/" + id;
    }

    @PostMapping("/cliente/servicios/{id}/incidente")
    public String incidente(@PathVariable Long id, @RequestParam("descripcion") String descripcion,
                            @AuthenticationPrincipal UsuarioDetalle detalle) {
        finalizacion.reportarIncidente(id, detalle.getUsuario().getId(), descripcion);
        return "redirect:/cliente/servicios/" + id;
    }
}