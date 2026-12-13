package com.manoamano.mano_a_mano.chat;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import com.manoamano.mano_a_mano.contratacion.model.EstadoCotizacion;
import com.manoamano.mano_a_mano.contratacion.model.EstadoServicio;
import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import com.manoamano.mano_a_mano.contratacion.repository.CotizacionRepository;
import com.manoamano.mano_a_mano.contratacion.repository.ServicioSolicitadoRepository;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;

class ChatAccesoServiceTest {

    private static final Long SERVICIO = 1L;
    private static final String CORREO = "persona@correo.com";

    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final ServicioSolicitadoRepository servicios = mock(ServicioSolicitadoRepository.class);
    private final CotizacionRepository cotizaciones = mock(CotizacionRepository.class);
    private final ChatAccesoService acceso = new ChatAccesoService(usuarios, servicios, cotizaciones);

    private Usuario preparar(EstadoServicio estado) {
        Usuario u = new Usuario();
        u.setId(7L);
        when(usuarios.findByCorreo(CORREO)).thenReturn(Optional.of(u));
        ServicioSolicitado s = mock(ServicioSolicitado.class);
        when(s.getEstado()).thenReturn(estado);
        when(servicios.findById(SERVICIO)).thenReturn(Optional.of(s));
        return u;
    }

    @Test
    void clienteDuenoEntraEnServicioActivo() {
        preparar(EstadoServicio.COTIZADO);
        when(servicios.existsByIdAndClienteId(SERVICIO, 7L)).thenReturn(true);
        assertDoesNotThrow(() -> acceso.verificar(SERVICIO, CORREO));
    }

    @Test
    void tecnicoConCotizacionVigenteEntra() {
        preparar(EstadoServicio.PROGRAMADO);
        when(cotizaciones.existsByServicioIdAndTecnicoUsuarioIdAndEstadoNot(
                SERVICIO, 7L, EstadoCotizacion.RECHAZADA)).thenReturn(true);
        assertDoesNotThrow(() -> acceso.verificar(SERVICIO, CORREO));
    }

    @Test
    void usuarioAjenoNoEntra() {
        preparar(EstadoServicio.EN_EJECUCION);
        assertThrows(AccessDeniedException.class, () -> acceso.verificar(SERVICIO, CORREO));
    }

    @Test
    void servicioFinalizadoNoTieneSala() {
        preparar(EstadoServicio.FINALIZADO);
        when(servicios.existsByIdAndClienteId(SERVICIO, 7L)).thenReturn(true);
        assertThrows(AccessDeniedException.class, () -> acceso.verificar(SERVICIO, CORREO));
    }

    @Test
    void servicioSinCotizacionesAunNoTieneSala() {
        preparar(EstadoServicio.SOLICITADO);
        when(servicios.existsByIdAndClienteId(SERVICIO, 7L)).thenReturn(true);
        assertThrows(AccessDeniedException.class, () -> acceso.verificar(SERVICIO, CORREO));
    }
}