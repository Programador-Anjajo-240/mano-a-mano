package com.manoamano.mano_a_mano.contratacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import com.manoamano.mano_a_mano.auditoria.AuditService;
import com.manoamano.mano_a_mano.contratacion.model.Cotizacion;
import com.manoamano.mano_a_mano.contratacion.model.EstadoServicio;
import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import com.manoamano.mano_a_mano.contratacion.repository.CotizacionRepository;
import com.manoamano.mano_a_mano.contratacion.repository.ServicioSolicitadoRepository;
import com.manoamano.mano_a_mano.model.TicketSoporte;
import com.manoamano.mano_a_mano.model.TransaccionPago;
import com.manoamano.mano_a_mano.pagos.service.PagoService;
import com.manoamano.mano_a_mano.repository.TicketSoporteRepository;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import com.manoamano.mano_a_mano.usuarios.model.TipoNotificacion;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.service.NotificacionService;

class FinalizacionServiceTest {

    private static final Long ID = 10L;
    private static final Long CLIENTE_ID = 1L;
    private static final Long TECNICO_ID = 7L;

    private final ServicioSolicitadoRepository servicios = mock(ServicioSolicitadoRepository.class);
    private final CotizacionRepository cotizaciones = mock(CotizacionRepository.class);
    private final PagoService pagos = mock(PagoService.class);
    private final TicketSoporteRepository tickets = mock(TicketSoporteRepository.class);
    private final NotificacionService notificaciones = mock(NotificacionService.class);
    private final AuditService auditoria = mock(AuditService.class);
    private final FinalizacionService service =
            new FinalizacionService(servicios, cotizaciones, pagos, tickets, notificaciones, auditoria);

    private final Usuario cliente = usuario(CLIENTE_ID, "cliente@demo.com");
    private final Usuario tecnico = usuario(TECNICO_ID, "tecnico@demo.com");

    private static Usuario usuario(Long id, String correo) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre("Persona " + id);
        u.setCorreo(correo);
        return u;
    }

    /** Crea un servicio real en el estado pedido, con una cotizacion aceptada del tecnico. */
    private ServicioSolicitado preparar(EstadoServicio estado) {
        ServicioSolicitado s = new ServicioSolicitado("Fuga en la cocina", "Calle 1 # 2-3", cliente);
        ReflectionTestUtils.setField(s, "id", ID);
        EstadoServicio[] camino = {EstadoServicio.COTIZADO, EstadoServicio.CONTRATADO,
                EstadoServicio.PROGRAMADO, EstadoServicio.EN_EJECUCION, EstadoServicio.FINALIZADO};
        for (EstadoServicio e : camino) {
            if (s.getEstado() == estado) {
                break;
            }
            s.cambiarEstado(e);
        }
        PerfilTecnico perfil = new PerfilTecnico();
        perfil.setUsuario(tecnico);
        Cotizacion cot = new Cotizacion(s, perfil);
        cot.responder(new BigDecimal("100000"), new BigDecimal("20000"));
        cot.aceptar();
        when(servicios.findById(ID)).thenReturn(Optional.of(s));
        when(cotizaciones.findByServicioId(ID)).thenReturn(List.of(cot));
        return s;
    }

    private void pagoRetenido() {
        TransaccionPago tx = new TransaccionPago();
        tx.setId(55L);
        when(pagos.buscarPorServicioId(ID)).thenReturn(tx);
    }

    // ----- Criterio 1: solo el tecnico finaliza, desde En Ejecucion -----

    @Test
    void tecnicoAsignadoFinalizaDesdeEnEjecucion() {
        ServicioSolicitado s = preparar(EstadoServicio.EN_EJECUCION);
        service.finalizar(ID, TECNICO_ID);
        assertEquals(EstadoServicio.FINALIZADO, s.getEstado());
        assertNotNull(s.getFechaFinalizacion());
        verify(notificaciones).notificar(eq(cliente), eq(TipoNotificacion.SERVICIO_FINALIZADO),
                anyString(), anyString());
    }

    @Test
    void noSeFinalizaSiNoEstaEnEjecucion() {
        ServicioSolicitado s = preparar(EstadoServicio.PROGRAMADO);
        assertThrows(IllegalStateException.class, () -> service.finalizar(ID, TECNICO_ID));
        assertEquals(EstadoServicio.PROGRAMADO, s.getEstado());
    }

    @Test
    void otroTecnicoNoPuedeFinalizar() {
        ServicioSolicitado s = preparar(EstadoServicio.EN_EJECUCION);
        assertThrows(AccessDeniedException.class, () -> service.finalizar(ID, 99L));
        assertEquals(EstadoServicio.EN_EJECUCION, s.getEstado());
    }

    @Test
    void elClienteNoPuedeFinalizar() {
        ServicioSolicitado s = preparar(EstadoServicio.EN_EJECUCION);
        assertThrows(AccessDeniedException.class, () -> service.finalizar(ID, CLIENTE_ID));
        assertEquals(EstadoServicio.EN_EJECUCION, s.getEstado());
    }

    // ----- Criterio 3: la aprobacion libera el pago -----

    @Test
    void aprobarLiberaElPagoRetenido() {
        ServicioSolicitado s = preparar(EstadoServicio.FINALIZADO);
        pagoRetenido();
        service.aprobar(ID, CLIENTE_ID);
        verify(pagos).liberarPago(55L);
        assertNotNull(s.getFechaAprobacion());
    }

    @Test
    void soloElDuenoPuedeAprobar() {
        preparar(EstadoServicio.FINALIZADO);
        pagoRetenido();
        assertThrows(AccessDeniedException.class, () -> service.aprobar(ID, 2L));
        verify(pagos, never()).liberarPago(anyLong());
    }

    @Test
    void noSeApruebaUnServicioQueNoEstaFinalizado() {
        preparar(EstadoServicio.EN_EJECUCION);
        pagoRetenido();
        assertThrows(IllegalStateException.class, () -> service.aprobar(ID, CLIENTE_ID));
        verify(pagos, never()).liberarPago(anyLong());
    }

    @Test
    void noSeApruebaDosVeces() {
        preparar(EstadoServicio.FINALIZADO);
        pagoRetenido();
        service.aprobar(ID, CLIENTE_ID);
        assertThrows(IllegalStateException.class, () -> service.aprobar(ID, CLIENTE_ID));
        verify(pagos, times(1)).liberarPago(55L);
    }

    // ----- Criterio 2: el cliente puede reportar un incidente -----

    @Test
    void incidenteCreaTicketYNoLiberaElPago() {
        ServicioSolicitado s = preparar(EstadoServicio.FINALIZADO);
        service.reportarIncidente(ID, CLIENTE_ID, "No arreglaron la fuga");
        ArgumentCaptor<TicketSoporte> captor = ArgumentCaptor.forClass(TicketSoporte.class);
        verify(tickets).save(captor.capture());
        assertEquals(ID, captor.getValue().getServicioId());
        assertEquals(CLIENTE_ID, captor.getValue().getUsuarioId());
        assertEquals("ABIERTO", captor.getValue().getEstado());
        assertTrue(s.isIncidenteReportado());
        verify(pagos, never()).liberarPago(anyLong());
    }

    @Test
    void conIncidenteNoSePuedeAprobar() {
        preparar(EstadoServicio.FINALIZADO);
        pagoRetenido();
        service.reportarIncidente(ID, CLIENTE_ID, "Quedo mal instalado");
        assertThrows(IllegalStateException.class, () -> service.aprobar(ID, CLIENTE_ID));
        verify(pagos, never()).liberarPago(anyLong());
    }

    @Test
    void incidenteSinDescripcionSeRechaza() {
        preparar(EstadoServicio.FINALIZADO);
        assertThrows(IllegalStateException.class, () -> service.reportarIncidente(ID, CLIENTE_ID, "   "));
        verify(tickets, never()).save(any());
    }
}