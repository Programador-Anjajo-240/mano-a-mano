package com.manoamano.mano_a_mano.soporte;

import com.manoamano.mano_a_mano.auditoria.AuditService;
import com.manoamano.mano_a_mano.auditoria.TipoEvento;
import com.manoamano.mano_a_mano.contratacion.model.EstadoCotizacion;
import com.manoamano.mano_a_mano.contratacion.model.EstadoServicio;
import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import com.manoamano.mano_a_mano.contratacion.repository.CotizacionRepository;
import com.manoamano.mano_a_mano.contratacion.repository.ServicioSolicitadoRepository;
import com.manoamano.mano_a_mano.model.TicketSoporte;
import com.manoamano.mano_a_mano.model.TransaccionPago;
import com.manoamano.mano_a_mano.pagos.service.PagoService;
import com.manoamano.mano_a_mano.repository.TicketSoporteRepository;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SoporteService {

    private final TicketSoporteRepository tickets;
    private final ServicioSolicitadoRepository servicios;
    private final CotizacionRepository cotizaciones;
    private final UsuarioRepository usuarios;
    private final PagoService pagos;
    private final AuditService auditoria;

    public SoporteService(TicketSoporteRepository tickets, ServicioSolicitadoRepository servicios,
                          CotizacionRepository cotizaciones, UsuarioRepository usuarios,
                          PagoService pagos, AuditService auditoria) {
        this.tickets = tickets;
        this.servicios = servicios;
        this.cotizaciones = cotizaciones;
        this.usuarios = usuarios;
        this.pagos = pagos;
        this.auditoria = auditoria;
    }

    @Transactional
    public TicketSoporte crear(Long servicioId, Usuario usuario, String asunto, String descripcion) {
        String titulo = texto(asunto, 150, "Escribe el asunto");
        String detalle = texto(descripcion, 1000, "Describe el incidente");

        ServicioSolicitado servicio = servicios.findById(servicioId)
                .orElseThrow(() -> new IllegalStateException("No existe el servicio #" + servicioId));
        var aceptada = cotizaciones.findByServicioId(servicioId).stream()
                .filter(c -> c.getEstado() == EstadoCotizacion.ACEPTADA && c.getTecnico() != null)
                .findFirst();

        boolean esCliente = servicio.getCliente() != null
                && servicio.getCliente().getId().equals(usuario.getId());
        boolean esTecnico = aceptada.isPresent()
                && aceptada.get().getTecnico().getUsuario().getId().equals(usuario.getId());
        if (!esCliente && !esTecnico) {
            throw new AccessDeniedException("Solo puedes reportar tus propios servicios");
        }
        if (aceptada.isEmpty() || servicio.getEstado() == EstadoServicio.CANCELADO) {
            throw new IllegalStateException("Solo se reportan servicios contratados");
        }
        PlazoReporte.exigir(servicio);
        if (tickets.existsByServicioIdAndUsuarioIdAndEstado(servicioId, usuario.getId(), "ABIERTO")) {
            throw new IllegalStateException("Ya tienes un ticket abierto para este servicio");
        }

        TicketSoporte ticket = new TicketSoporte();
        ticket.setServicioId(servicioId);
        ticket.setUsuarioId(usuario.getId());
        ticket.setAsunto(titulo);
        ticket.setDescripcion(detalle);
        ticket.setEstado("ABIERTO");
        return tickets.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketSoporte> misTickets(Long usuarioId) {
        return tickets.findByUsuarioId(usuarioId).stream()
                .sorted(Comparator.comparing(TicketSoporte::getId).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketSoporte> todos() {
        return tickets.findAll().stream()
                .sorted(Comparator.comparing((TicketSoporte t) -> !"ABIERTO".equals(t.getEstado()))
                        .thenComparing(TicketSoporte::getId, Comparator.reverseOrder()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<Long, String> nombres(List<TicketSoporte> lista) {
        List<Long> ids = lista.stream().map(TicketSoporte::getUsuarioId).distinct().toList();
        return usuarios.findAllById(ids).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNombre));
    }

    @Transactional
    public void resolver(Long ticketId, String respuesta, String decisionPago, Usuario admin) {
        TicketSoporte ticket = tickets.findById(ticketId)
                .orElseThrow(() -> new IllegalStateException("No existe el ticket #" + ticketId));
        if (!"ABIERTO".equals(ticket.getEstado())) {
            throw new IllegalStateException("Este ticket ya fue resuelto");
        }
        ticket.setRespuestaAdmin(texto(respuesta, 1000, "Escribe la respuesta"));

        if ("LIBERAR".equals(decisionPago) || "REEMBOLSAR".equals(decisionPago)) {
            TransaccionPago pago = pagos.buscarPorServicioId(ticket.getServicioId());
            if ("LIBERAR".equals(decisionPago)) {
                pagos.liberarPago(pago.getId());
            } else {
                pagos.reembolsarPago(pago.getId());
            }
            auditoria.registrar(TipoEvento.PAGO, admin.getCorreo(),
                    "Disputa del ticket #" + ticketId + ": " + decisionPago, null);
        }

        ticket.setEstado("RESUELTO");
        ticket.setFechaResolucion(LocalDateTime.now());
        tickets.save(ticket);
    }

    private String texto(String valor, int maximo, String mensajeVacio) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException(mensajeVacio);
        }
        String limpio = valor.trim();
        return limpio.length() > maximo ? limpio.substring(0, maximo) : limpio;
    }
}
