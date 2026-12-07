package com.manoamano.mano_a_mano.calificaciones;

import com.manoamano.mano_a_mano.model.Calificacion;
import com.manoamano.mano_a_mano.repository.CalificacionRepository;
import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import com.manoamano.mano_a_mano.usuarios.repository.PerfilTecnicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalificacionServiceTest {

    @Mock CalificacionRepository calificaciones;
    @Mock PerfilTecnicoRepository perfiles;
    @InjectMocks CalificacionService service;

    private Calificacion conNota(int nota) {
        Calificacion c = new Calificacion();
        c.setPuntuacion(nota);
        return c;
    }

    @Test
    void sinPuntuacionSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> service.registrar(10L, 1L, 7L, null, "ok"));
        verify(calificaciones, never()).save(any());
    }

    @Test
    void puntuacionFueraDeRangoSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> service.registrar(10L, 1L, 7L, 6, "ok"));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(10L, 1L, 7L, 0, "ok"));
        verify(calificaciones, never()).save(any());
    }

    @Test
    void servicioYaCalificadoSeRechaza() {
        when(calificaciones.findByServicioId(10L)).thenReturn(Optional.of(new Calificacion()));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(10L, 1L, 7L, 5, "ok"));
        verify(calificaciones, never()).save(any());
    }

    @Test
    void calculaPromedioDelTecnico() {
        PerfilTecnico perfil = new PerfilTecnico();
        when(calificaciones.findByServicioId(10L)).thenReturn(Optional.empty());
        when(perfiles.findByUsuarioId(7L)).thenReturn(Optional.of(perfil));
        when(calificaciones.findByTecnicoId(7L)).thenReturn(List.of(conNota(5), conNota(4)));

        service.registrar(10L, 1L, 7L, 4, "Buen trabajo");

        verify(calificaciones).save(any(Calificacion.class));
        assertEquals(4.5, perfil.getPromedioCalificacion().doubleValue(), 0.001);
    }
}