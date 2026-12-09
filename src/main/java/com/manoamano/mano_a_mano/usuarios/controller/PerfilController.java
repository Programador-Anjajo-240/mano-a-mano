package com.manoamano.mano_a_mano.usuarios.controller;

import com.manoamano.mano_a_mano.usuarios.dto.PerfilForm;
import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.service.AlmacenamientoService;
import com.manoamano.mano_a_mano.usuarios.service.PerfilService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class PerfilController {

    private final PerfilService perfilService;
    private final AlmacenamientoService almacenamiento;

    public PerfilController(PerfilService perfilService, AlmacenamientoService almacenamiento) {
        this.perfilService = perfilService;
        this.almacenamiento = almacenamiento;
    }

    @GetMapping("/perfil")
    public String ver(Authentication auth, Model model) {
        Usuario u = perfilService.buscarPorCorreo(auth.getName());
        model.addAttribute("form", perfilService.cargarForm(u));
        model.addAttribute("fotoUrl", u.getFotoUrl());
        return "perfil";
    }

    @PostMapping("/perfil")
    public String guardar(@Valid @ModelAttribute("form") PerfilForm form,
                          BindingResult errores,
                          Authentication auth,
                          HttpServletRequest request,
                          Model model) throws Exception {
        Usuario actual = perfilService.buscarPorCorreo(auth.getName());
        String correoAnterior = actual.getCorreo();
        model.addAttribute("fotoUrl", actual.getFotoUrl());
        if (errores.hasErrors()) {
            return "perfil";
        }
        try {
            Usuario actualizado = perfilService.actualizar(actual.getId(), form);
            if (!actualizado.getCorreo().equals(correoAnterior)) {
                request.logout(); // el correo es el usuario de login: debe volver a entrar
                return "redirect:/login?logout";
            }
        } catch (ReglaNegocioException e) {
            model.addAttribute("errorNegocio", e.getMessage());
            return "perfil";
        }
        return "redirect:/perfil?exito";
    }

    @GetMapping("/perfil/foto")
    public ResponseEntity<Resource> foto(Authentication auth) {
        Usuario u = perfilService.buscarPorCorreo(auth.getName());
        if (u.getFotoUrl() == null) {
            return ResponseEntity.notFound().build();
        }
        String nombre = u.getFotoUrl().toLowerCase();
        MediaType tipo = nombre.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(almacenamiento.cargar(u.getFotoUrl()));
    }
}