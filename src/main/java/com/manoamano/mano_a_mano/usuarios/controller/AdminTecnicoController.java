package com.manoamano.mano_a_mano.usuarios.controller;

import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.EstadoTecnico;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import com.manoamano.mano_a_mano.usuarios.repository.CategoriaTecnicoRepository;
import com.manoamano.mano_a_mano.usuarios.repository.PerfilTecnicoRepository;
import com.manoamano.mano_a_mano.usuarios.service.AlmacenamientoService;
import com.manoamano.mano_a_mano.usuarios.service.ValidacionTecnicoService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class AdminTecnicoController {

    private final PerfilTecnicoRepository perfiles;
    private final CategoriaTecnicoRepository categoriasTecnico;
    private final AlmacenamientoService almacenamiento;
    private final ValidacionTecnicoService validacion;

    public AdminTecnicoController(PerfilTecnicoRepository perfiles,
                                  CategoriaTecnicoRepository categoriasTecnico,
                                  AlmacenamientoService almacenamiento,ValidacionTecnicoService validacion){
        this.perfiles = perfiles;
        this.categoriasTecnico = categoriasTecnico;
        this.almacenamiento = almacenamiento;
        this.validacion = validacion;
    }

    @GetMapping("/admin/tecnicos")
    public String listarPendientes(Model model) {
        model.addAttribute("perfiles", perfiles.findByEstado(EstadoTecnico.PENDIENTE));
        return "admin-tecnicos";
    }

    @GetMapping("/admin/tecnicos/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        PerfilTecnico p = perfiles.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("Técnico no encontrado"));
        model.addAttribute("perfil", p);
        model.addAttribute("especialidades", categoriasTecnico.findByPerfilId(id));
        return "admin-tecnico-detalle";
    }

    @GetMapping("/admin/tecnicos/{id}/documento/{n}")
    public ResponseEntity<Resource> documento(@PathVariable Long id, @PathVariable int n) {
        PerfilTecnico p = perfiles.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("Técnico no encontrado"));
        String[] rutas = p.getDocumentosUrl().split(";");
        if (n < 0 || n >= rutas.length) {
            throw new ReglaNegocioException("Documento no existe");
        }
        Resource recurso = almacenamiento.cargar(rutas[n]);
                String nombre = rutas[n].toLowerCase();
        org.springframework.http.MediaType tipo = nombre.endsWith(".pdf")
                ? org.springframework.http.MediaType.APPLICATION_PDF
                : nombre.endsWith(".png")
                    ? org.springframework.http.MediaType.IMAGE_PNG
                    : org.springframework.http.MediaType.IMAGE_JPEG;

        return ResponseEntity.ok()
                .contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(recurso);
    }

    @PostMapping("/admin/tecnicos/{id}/aprobar")
    public String aprobar(@PathVariable Long id,
                      @RequestParam(defaultValue = "false") boolean checklistAntecedentes,
                      RedirectAttributes ra) {
    try {
        validacion.aprobar(id, checklistAntecedentes);
        ra.addFlashAttribute("mensaje", "Técnico aprobado");
        return "redirect:/admin/tecnicos";
    } catch (ReglaNegocioException e) {
        ra.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/tecnicos/" + id;
    }
    }

    @PostMapping("/admin/tecnicos/{id}/rechazar")
    public String rechazar(@PathVariable Long id,
                       @RequestParam(defaultValue = "") String motivo,
                       RedirectAttributes ra) {
    try {
        validacion.rechazar(id, motivo);
        ra.addFlashAttribute("mensaje", "Técnico rechazado y notificado por correo");
        return "redirect:/admin/tecnicos";
    } catch (ReglaNegocioException e) {
        ra.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/tecnicos/" + id;
    }
    }
}