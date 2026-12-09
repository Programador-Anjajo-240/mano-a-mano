package com.manoamano.mano_a_mano.contratacion.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.manoamano.mano_a_mano.contratacion.dto.CotizacionForm;
import com.manoamano.mano_a_mano.contratacion.service.ContratacionService;
import com.manoamano.mano_a_mano.usuarios.security.UsuarioDetalle;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/tecnico/cotizaciones")
public class TecnicoCotizacionController {

    private final ContratacionService contratacionService;

    public TecnicoCotizacionController(ContratacionService contratacionService) {
        this.contratacionService = contratacionService;
    }

    @GetMapping
    public String bandeja(@AuthenticationPrincipal UsuarioDetalle detalle, Model model) {
        model.addAttribute("cotizaciones",
                contratacionService.cotizacionesDelTecnico(detalle.getUsuario().getId()));
        return "contratacion/tecnico-cotizaciones";
    }

    @GetMapping("/{id}/responder")
    public String formulario(@PathVariable Long id,@AuthenticationPrincipal UsuarioDetalle detalle,
                            Model model) {
        model.addAttribute("cotizacion",
                contratacionService.buscarCotizacionDelTecnico(id, detalle.getUsuario().getId()));
        model.addAttribute("cotizacionId", id);
        model.addAttribute("cotizacionForm", new CotizacionForm());
        return "contratacion/cotizacion-form";
    }

    @PostMapping("/{id}/responder")
    public String responder(@PathVariable Long id,
                            @Valid @ModelAttribute("cotizacionForm") CotizacionForm form,
                            BindingResult result,
                            @AuthenticationPrincipal UsuarioDetalle detalle,
                            Model model) {
        Long usuarioId = detalle.getUsuario().getId();
        if (result.hasErrors()) {
            model.addAttribute("cotizacion", contratacionService.buscarCotizacionDelTecnico(id, usuarioId));
            model.addAttribute("cotizacionId", id);
            return "contratacion/cotizacion-form";
        }
        contratacionService.responderCotizacion(id, usuarioId, form);
        return "redirect:/tecnico/cotizaciones";
    }
}