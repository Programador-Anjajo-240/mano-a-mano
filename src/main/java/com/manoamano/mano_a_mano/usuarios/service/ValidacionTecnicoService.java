package com.manoamano.mano_a_mano.usuarios.service;

import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.EstadoTecnico;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import com.manoamano.mano_a_mano.usuarios.repository.PerfilTecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ValidacionTecnicoService {

    private final PerfilTecnicoRepository perfiles;
    private final CorreoService correoService;

    public ValidacionTecnicoService(PerfilTecnicoRepository perfiles, CorreoService correoService) {
        this.perfiles = perfiles;
        this.correoService = correoService;
    }

    @Transactional
    public void aprobar(Long perfilId, boolean checklistAntecedentes) {
        if (!checklistAntecedentes) {
            throw new ReglaNegocioException("Debes confirmar la revisión de antecedentes antes de aprobar");
        }
        PerfilTecnico p = perfiles.findById(perfilId)
                .orElseThrow(() -> new ReglaNegocioException("Técnico no encontrado"));
        if (p.getEstado() != EstadoTecnico.PENDIENTE) {
            throw new ReglaNegocioException("Este técnico ya fue evaluado");
        }
        p.setEstado(EstadoTecnico.APROBADO);
        p.setMotivoRechazo(null);
        perfiles.save(p);
    }

    @Transactional
    public void rechazar(Long perfilId, String motivo) {
    if (motivo == null || motivo.isBlank()) {
        throw new ReglaNegocioException("Debes escribir el motivo del rechazo");
    }
    PerfilTecnico p = perfiles.findById(perfilId)
            .orElseThrow(() -> new ReglaNegocioException("Técnico no encontrado"));
    if (p.getEstado() != EstadoTecnico.PENDIENTE) {
        throw new ReglaNegocioException("Este técnico ya fue evaluado");
    }
    p.setEstado(EstadoTecnico.RECHAZADO);
    p.setMotivoRechazo(motivo.trim());
    perfiles.save(p);
    correoService.enviarRechazo(p.getUsuario().getCorreo(), p.getUsuario().getNombre(), motivo.trim());
    }
}