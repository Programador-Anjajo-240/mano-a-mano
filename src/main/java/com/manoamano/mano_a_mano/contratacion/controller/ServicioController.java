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
import org.springframework.web.bind.annotation.RequestParam;

import com.manoamano.mano_a_mano.contratacion.dto.ServicioForm;
import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import com.manoamano.mano_a_mano.contratacion.service.ContratacionService;
import com.manoamano.mano_a_mano.usuarios.security.UsuarioDetalle;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/servicios")
public class ServicioController {

    private final ContratacionService contratacionService;

    public ServicioController(ContratacionService contratacionService) {
        this.contratacionService = contratacionService;
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("servicioForm", new ServicioForm());
        return "contratacion/servicio-form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("servicioForm") ServicioForm form,
                        BindingResult result,
                        @AuthenticationPrincipal UsuarioDetalle detalle) {
        if (result.hasErrors()) {
            return "contratacion/servicio-form";
        }

        ServicioSolicitado servicio;
        if (detalle != null && detalle.getUsuario() != null && detalle.getUsuario().getId() != null) {
            servicio = contratacionService.crearServicio(form, detalle.getUsuario().getId());
        } else {
            servicio = contratacionService.crearServicio(form);
        }

        return "redirect:/servicios/" + servicio.getId();
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("servicio", contratacionService.buscarPorId(id));
        model.addAttribute("cotizaciones", contratacionService.listarCotizaciones(id));
        return "contratacion/servicio-detalle";
    }

    @PostMapping("/{id}/cotizaciones")
    public String pedirCotizacion(@PathVariable Long id,
                                    @RequestParam(name = "tecnicoId", required = false) Long tecnicoId) {
        if (tecnicoId != null) {
            contratacionService.pedirCotizacion(id, tecnicoId);
        } else {
            contratacionService.pedirCotizacion(id);
        }
        return "redirect:/servicios/" + id;
    }
}