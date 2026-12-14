package com.manoamano.mano_a_mano.soporte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.manoamano.mano_a_mano.auditoria.AuditService;
import com.manoamano.mano_a_mano.contratacion.model.Cotizacion;
import com.manoamano.mano_a_mano.contratacion.model.EstadoCotizacion;
import com.manoamano.mano_a_mano.contratacion.model.EstadoServicio;
import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import com.manoamano.mano_a_mano.contratacion.repository.CotizacionRepository;
import com.manoamano.mano_a_mano.contratacion.repository.ServicioSolicitadoRepository;
import com.manoamano.mano_a_mano.model.TicketSoporte;
import com.manoamano.mano_a_mano.model.TransaccionPago;
import com.manoamano.mano_a_mano.pagos.service.PagoService;
import com.manoamano.mano_a_mano.repository.TicketSoporteRepository;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

class SoporteServiceTest {

    private final TicketSoporteRepository tickets = mock(TicketSoporteRepository.class);
    private final ServicioSolicitadoRepository servicios = mock(ServicioSolicitadoRepository.class);
    private final CotizacionRepository cotizaciones = mock(CotizacionRepository.class);
    private final PagoService pagos = mock(PagoService.class);
    private final SoporteService soporte = new SoporteService(tickets, servicios, cotizaciones,
            mock(UsuarioRepository.class), pagos, mock(AuditService.class));

    private final ServicioSolicitado servicio = mock(ServicioSolicitado.class);
    private final Usuario cliente = usuario(1L);

    private static Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setId(id);
        return u;
    }

    @BeforeEach
    void preparar() {
        PerfilTecnico perfil = new PerfilTecnico();
        perfil.setUsuario(usuario(2L));
        Cotizacion cotizacion = mock(Cotizacion.class);
        when(cotizacion.getEstado()).thenReturn(EstadoCotizacion.ACEPTADA);
        when(cotizacion.getTecnico()).thenReturn(perfil);
        when(servicio.getCliente()).thenReturn(cliente);
        when(servicio.getEstado()).thenReturn(EstadoServicio.FINALIZADO);
        when(servicio.getFechaFinalizacion()).thenReturn(LocalDateTime.now().minusDays(2));
        when(servicios.findById(5L)).thenReturn(Optional.of(servicio));
        when(cotizaciones.findByServicioId(5L)).thenReturn(List.of(cotizacion));
        when(tickets.save(any(TicketSoporte.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void elClienteCreaUnTicket() {
        TicketSoporte ticket = soporte.crear(5L, cliente, "Falla", "Sigue la fuga");
        assertEquals("ABIERTO", ticket.getEstado());
    }

    @Test
    void rechazaServiciosDeMasDe30Dias() {
        when(servicio.getFechaFinalizacion()).thenReturn(LocalDateTime.now().minusDays(31));
        assertThrows(IllegalStateException.class,
                () -> soporte.crear(5L, cliente, "Falla", "Sigue la fuga"));
    }

    @Test
    void rechazaAUnExtrano() {
        assertThrows(AccessDeniedException.class,
                () -> soporte.crear(5L, usuario(9L), "Falla", "Sigue la fuga"));
    }

    @Test
    void elAdminResuelveYReembolsa() {
        TicketSoporte ticket = new TicketSoporte();
        ticket.setServicioId(5L);
        ticket.setEstado("ABIERTO");
        TransaccionPago pago = new TransaccionPago();
        pago.setId(8L);
        when(tickets.findById(3L)).thenReturn(Optional.of(ticket));
        when(pagos.buscarPorServicioId(5L)).thenReturn(pago);

        soporte.resolver(3L, "Se devuelve el dinero", "REEMBOLSAR", usuario(4L));

        assertEquals("RESUELTO", ticket.getEstado());
        verify(pagos).reembolsarPago(8L);
    }
}
