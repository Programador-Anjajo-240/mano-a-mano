package com.manoamano.mano_a_mano.calificaciones;

import com.manoamano.mano_a_mano.model.Calificacion;
import com.manoamano.mano_a_mano.repository.CalificacionRepository;
import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import com.manoamano.mano_a_mano.usuarios.repository.PerfilTecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CalificacionService {

    private final CalificacionRepository calificaciones;
    private final PerfilTecnicoRepository perfiles;

    public CalificacionService(CalificacionRepository calificaciones, PerfilTecnicoRepository perfiles) {
        this.calificaciones = calificaciones;
        this.perfiles = perfiles;
    }

    @Transactional
    public Calificacion registrar(Long servicioId, Long clienteId, Long tecnicoId,
                                  Integer puntuacion, String comentario) {
        // Regla: la calificacion es obligatoria y va de 1 a 5
        if (puntuacion == null || puntuacion < 1 || puntuacion > 5) {
            throw new ReglaNegocioException("La calificacion es obligatoria y debe estar entre 1 y 5");
        }
        if (comentario != null && comentario.length() > 600) {
            throw new ReglaNegocioException("El comentario no puede superar 600 caracteres");
        }
        // Regla: un servicio solo se califica una vez
        if (calificaciones.findByServicioId(servicioId).isPresent()) {
            throw new ReglaNegocioException("Este servicio ya fue calificado");
        }

        Calificacion c = new Calificacion();
        c.setServicioId(servicioId);
        c.setClienteId(clienteId);
        c.setTecnicoId(tecnicoId);
        c.setPuntuacion(puntuacion);
        c.setComentario(comentario == null || comentario.isBlank() ? null : comentario.trim());
        calificaciones.save(c);

        recalcularPromedio(tecnicoId);
        return c;
    }

    // Promedio de todas las calificaciones del tecnico, con 2 decimales, guardado en su perfil
    private void recalcularPromedio(Long tecnicoId) {
        PerfilTecnico perfil = perfiles.findByUsuarioId(tecnicoId)
                .orElseThrow(() -> new ReglaNegocioException("El tecnico no tiene perfil"));
        List<Calificacion> lista = calificaciones.findByTecnicoId(tecnicoId);
        double promedio = lista.stream().mapToInt(Calificacion::getPuntuacion).average().orElse(0);
        perfil.setPromedioCalificacion(BigDecimal.valueOf(promedio).setScale(2, RoundingMode.HALF_UP).doubleValue());
        perfiles.save(perfil);
    }
}