package com.manoamano.mano_a_mano.contratacion.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.manoamano.mano_a_mano.contratacion.service.ContratacionService;
import com.manoamano.mano_a_mano.usuarios.security.UsuarioDetalle;

@Controller
@RequestMapping("/cliente/cotizaciones")
public class ClienteCotizacionController {

    private final ContratacionService contratacionService;

    public ClienteCotizacionController(ContratacionService contratacionService) {
        this.contratacionService = contratacionService;
    }

    @PostMapping("/{id}/aceptar")
    public String aceptar(@PathVariable Long id, @AuthenticationPrincipal UsuarioDetalle detalle) {
        Long servicioId = contratacionService.aceptarCotizacion(id, detalle.getUsuario().getId());
        return "redirect:/cliente/servicios/" + servicioId;
    }

    @PostMapping("/{id}/rechazar")
    public String rechazar(@PathVariable Long id, @AuthenticationPrincipal UsuarioDetalle detalle) {
        Long servicioId = contratacionService.rechazarCotizacion(id, detalle.getUsuario().getId());
        return "redirect:/cliente/servicios/" + servicioId;
    }
}