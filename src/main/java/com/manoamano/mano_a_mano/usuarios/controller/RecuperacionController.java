package com.manoamano.mano_a_mano.usuarios.controller;

import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.service.RecuperacionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RecuperacionController {

    private final RecuperacionService recuperacion;

    public RecuperacionController(RecuperacionService recuperacion) {
        this.recuperacion = recuperacion;
    }

    @GetMapping("/recuperar")
    public String formularioCorreo() {
        return "recuperar";
    }

    @PostMapping("/recuperar")
    public String enviarEnlace(@RequestParam String correo) {
        recuperacion.solicitar(correo);
        return "redirect:/recuperar?enviado";
    }

    @GetMapping("/restablecer")
    public String formularioClave(@RequestParam String token, Model model) {
        try {
            recuperacion.validarToken(token);
            model.addAttribute("token", token);
            return "restablecer";
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return "restablecer";
        }
    }

    @PostMapping("/restablecer")
    public String guardarClave(@RequestParam String token,
                               @RequestParam String contrasena,
                               @RequestParam String confirmar,
                               Model model) {
        try {
            recuperacion.restablecer(token, contrasena, confirmar);
            return "redirect:/login?clave";
        } catch (ReglaNegocioException e) {
            model.addAttribute("token", token);
            model.addAttribute("error", e.getMessage());
            return "restablecer";
        }
    }
}