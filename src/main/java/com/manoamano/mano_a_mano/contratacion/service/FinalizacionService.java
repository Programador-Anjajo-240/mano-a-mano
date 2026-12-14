package com.manoamano.mano_a_mano.contratacion.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manoamano.mano_a_mano.auditoria.AuditService;
import com.manoamano.mano_a_mano.auditoria.TipoEvento;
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
import com.manoamano.mano_a_mano.usuarios.model.TipoNotificacion;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.service.NotificacionService;

/** Cierre del servicio (#32): el tecnico finaliza, el cliente aprueba o reporta un incidente. */
@Service
public class FinalizacionService {

    private static final int MAX_INCIDENTE = 1000;

    private final ServicioSolicitadoRepository servicios;
    private final CotizacionRepository cotizaciones;
    private final PagoService pagos;
    private final TicketSoporteRepository tickets;
    private final NotificacionService notificaciones;
    private final AuditService auditoria;

    public FinalizacionService(ServicioSolicitadoRepository servicios, CotizacionRepository cotizaciones,
                               PagoService pagos, TicketSoporteRepository tickets,
                               NotificacionService notificaciones, AuditService auditoria) {
        this.servicios = servicios;
        this.cotizaciones = cotizaciones;
        this.pagos = pagos;
        this.tickets = tickets;
        this.notificaciones = notificaciones;
        this.auditoria = auditoria;
    }

    /** Trabajos del tecnico: las cotizaciones que el cliente acepto. */
    @Transactional(readOnly = true)
    public List<Cotizacion> trabajosDelTecnico(Long tecnicoUsuarioId) {
        return cotizaciones.findByTecnicoUsuarioId(tecnicoUsuarioId).stream()
                .filter(c -> c.getEstado() == EstadoCotizacion.ACEPTADA)
                .toList();
    }

    /** Solo el tecnico asignado puede finalizar, y solo desde EN_EJECUCION. */
    @Transactional
    public ServicioSolicitado finalizar(Long servicioId, Long tecnicoUsuarioId) {
        ServicioSolicitado servicio = buscar(servicioId);
        Usuario tecnico = tecnicoDelServicio(servicio);
        if (!tecnico.getId().equals(tecnicoUsuarioId)) {
            throw new AccessDeniedException("Solo el tecnico asignado puede finalizar este servicio");
        }
        if (servicio.getEstado() != EstadoServicio.EN_EJECUCION) {
            throw new IllegalStateException("Solo se puede finalizar un servicio que esta en ejecucion");
        }
        servicio.marcarFinalizado();

        notificaciones.notificar(servicio.getCliente(), TipoNotificacion.SERVICIO_FINALIZADO,
                "El tecnico marco el servicio #" + servicioId
                        + " como finalizado. Revisalo y apruebalo, o reporta un incidente.",
                "/cliente/servicios/" + servicioId);
        return servicio;
    }

    /** El cliente aprueba: se marca la aprobacion y se libera el pago retenido. */
    @Transactional
    public ServicioSolicitado aprobar(Long servicioId, Long clienteId) {
        ServicioSolicitado servicio = buscar(servicioId);
        verificarDueno(servicio, clienteId);
        servicio.aprobarPorCliente();

        TransaccionPago pago = pagos.buscarPorServicioId(servicioId);
        pagos.liberarPago(pago.getId());

        Usuario tecnico = tecnicoDelServicio(servicio);
        notificaciones.notificar(tecnico, TipoNotificacion.PAGO_LIBERADO,
                "El cliente aprobo el servicio #" + servicioId + " y se libero tu pago.",
                "/tecnico/servicios");
        auditoria.registrar(TipoEvento.PAGO, servicio.getCliente().getCorreo(),
                "Pago liberado por aprobacion del cliente. Servicio #" + servicioId
                        + ", transaccion #" + pago.getId(), null);
        return servicio;
    }

    /** El cliente reporta un problema: se abre un ticket de soporte y el pago sigue retenido. */
    @Transactional
    public TicketSoporte reportarIncidente(Long servicioId, Long clienteId, String descripcion) {
        ServicioSolicitado servicio = buscar(servicioId);
        verificarDueno(servicio, clienteId);
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalStateException("Describe el incidente que encontraste");
        }
        String texto = descripcion.trim();
        if (texto.length() > MAX_INCIDENTE) {
            texto = texto.substring(0, MAX_INCIDENTE);
        }
        com.manoamano.mano_a_mano.soporte.PlazoReporte.exigir(servicio);
        servicio.registrarIncidente();

        TicketSoporte ticket = new TicketSoporte();
        ticket.setServicioId(servicioId);
        ticket.setUsuarioId(clienteId);
        ticket.setAsunto("Incidente en el servicio #" + servicioId);
        ticket.setDescripcion(texto);
        ticket.setEstado("ABIERTO");
        tickets.save(ticket);

        notificaciones.notificar(tecnicoDelServicio(servicio), TipoNotificacion.INCIDENTE_REPORTADO,
                "El cliente reporto un incidente en el servicio #" + servicioId
                        + ". El pago queda retenido hasta que lo revise el administrador.",
                "/tecnico/servicios");
        return ticket;
    }

    // ---------- Internos ----------

    private ServicioSolicitado buscar(Long servicioId) {
        return servicios.findById(servicioId)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado: " + servicioId));
    }

    private void verificarDueno(ServicioSolicitado servicio, Long clienteId) {
        if (servicio.getCliente() == null || !servicio.getCliente().getId().equals(clienteId)) {
            throw new AccessDeniedException("Este servicio no te pertenece");
        }
    }

    /** El tecnico del servicio es el de la cotizacion aceptada. */
    private Usuario tecnicoDelServicio(ServicioSolicitado servicio) {
        return cotizaciones.findByServicioId(servicio.getId()).stream()
                .filter(c -> c.getEstado() == EstadoCotizacion.ACEPTADA && c.getTecnico() != null)
                .map(c -> c.getTecnico().getUsuario())
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("Este servicio no tiene un tecnico asignado"));
    }
}