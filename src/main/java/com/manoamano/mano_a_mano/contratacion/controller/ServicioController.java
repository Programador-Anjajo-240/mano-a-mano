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
@RequestMapping("/cliente/servicios")
public class ServicioController {

    private final ContratacionService contratacionService;

    public ServicioController(ContratacionService contratacionService) {
        this.contratacionService = contratacionService;
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("servicioForm", new ServicioForm());
        model.addAttribute("categorias", contratacionService.listarCategorias());
        return "contratacion/servicio-form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("servicioForm") ServicioForm form,
                        BindingResult result,
                        @AuthenticationPrincipal UsuarioDetalle detalle,
                        Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", contratacionService.listarCategorias());
            return "contratacion/servicio-form";
        }
        ServicioSolicitado servicio =
                contratacionService.crearServicio(form, detalle.getUsuario().getId());
        return "redirect:/cliente/servicios/" + servicio.getId();
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioDetalle detalle,
                          Model model) {
        ServicioSolicitado servicio =
                contratacionService.buscarServicioDelCliente(id, detalle.getUsuario().getId());
        model.addAttribute("servicio", servicio);
        model.addAttribute("cotizaciones", contratacionService.listarCotizaciones(id));
        model.addAttribute("tecnicos", contratacionService.tecnicosDisponibles(servicio));
        return "contratacion/servicio-detalle";
    }

    @PostMapping("/{id}/cotizaciones")
    public String pedirCotizacion(@PathVariable Long id,
                                  @RequestParam("tecnicoId") Long tecnicoId,
                                  @AuthenticationPrincipal UsuarioDetalle detalle) {
        contratacionService.pedirCotizacion(id, tecnicoId, detalle.getUsuario().getId());
        return "redirect:/cliente/servicios/" + id;
    }
}