package com.manoamano.mano_a_mano.usuarios.controller;

import com.manoamano.mano_a_mano.usuarios.dto.RegistroTecnicoForm;
import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.repository.CategoriaServicioRepository;
import com.manoamano.mano_a_mano.usuarios.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistroTecnicoController {

    private final TecnicoService tecnicoService;
    private final CategoriaServicioRepository categorias;

    public RegistroTecnicoController(TecnicoService tecnicoService,
                                     CategoriaServicioRepository categorias) {
        this.tecnicoService = tecnicoService;
        this.categorias = categorias;
    }

    @GetMapping("/registro-tecnico")
    public String mostrarFormulario(Model model) {
        model.addAttribute("form", new RegistroTecnicoForm());
        model.addAttribute("categorias", categorias.findAll());
        return "registro-tecnico";
    }

    @PostMapping("/registro-tecnico")
    public String procesar(@Valid @ModelAttribute("form") RegistroTecnicoForm form,
                           BindingResult errores,
                           Model model) {
        model.addAttribute("categorias", categorias.findAll());
        if (errores.hasErrors()) {
            return "registro-tecnico";
        }
        try {
            tecnicoService.registrarTecnico(form);
        } catch (ReglaNegocioException e) {
            model.addAttribute("errorNegocio", e.getMessage());
            return "registro-tecnico";
        }
        return "redirect:/registro-tecnico?exito";
    }
}