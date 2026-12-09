package com.manoamano.mano_a_mano.usuarios.controller;

import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.service.NotificacionService;
import com.manoamano.mano_a_mano.usuarios.service.PerfilService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class NotificacionController {

    private final NotificacionService notificaciones;
    private final PerfilService perfilService;

    public NotificacionController(NotificacionService notificaciones, PerfilService perfilService) {
        this.notificaciones = notificaciones;
        this.perfilService = perfilService;
    }

    @GetMapping("/notificaciones")
    public String listar(Authentication auth, Model model) {
        Usuario u = perfilService.buscarPorCorreo(auth.getName());
        model.addAttribute("lista", notificaciones.listar(u.getId()));
        model.addAttribute("noLeidas", notificaciones.contarNoLeidas(u.getId()));
        return "notificaciones";
    }

    @PostMapping("/notificaciones/{id}/leida")
    public String marcarLeida(@PathVariable Long id, Authentication auth) {
        Usuario u = perfilService.buscarPorCorreo(auth.getName());
        try {
            notificaciones.marcarLeida(id, u.getId());
        } catch (ReglaNegocioException e) {
            // se ignora: no es del usuario o no existe
        }
        return "redirect:/notificaciones";
    }
}