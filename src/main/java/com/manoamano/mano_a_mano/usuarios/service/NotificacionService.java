package com.manoamano.mano_a_mano.usuarios.service;

import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.Notificacion;
import com.manoamano.mano_a_mano.usuarios.model.TipoNotificacion;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.NotificacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificacionService {

    private final NotificacionRepository notificaciones;
    private final CorreoService correoService;

    public NotificacionService(NotificacionRepository notificaciones, CorreoService correoService) {
        this.notificaciones = notificaciones;
        this.correoService = correoService;
    }

    /** Lo llaman los demás módulos cuando ocurre un evento. */
    @Transactional
    public void notificar(Usuario destino, TipoNotificacion tipo, String mensaje, String enlace) {
        Notificacion n = new Notificacion();
        n.setUsuario(destino);
        n.setTipo(tipo);
        n.setMensaje(mensaje);
        n.setEnlace(enlace);
        notificaciones.save(n);
        correoService.enviarNotificacion(destino.getCorreo(), destino.getNombre(),
                "Mano a Mano: " + titulo(tipo), mensaje);
    }

    public List<Notificacion> listar(Long usuarioId) {
        return notificaciones.findByUsuarioIdOrderByCreadaEnDesc(usuarioId);
    }

    public long contarNoLeidas(Long usuarioId) {
        return notificaciones.countByUsuarioIdAndLeidaFalse(usuarioId);
    }

    @Transactional
    public void marcarLeida(Long id, Long usuarioId) {
        Notificacion n = notificaciones.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("Notificación no encontrada"));
        if (!n.getUsuario().getId().equals(usuarioId)) {
            throw new ReglaNegocioException("No autorizado");
        }
        n.setLeida(true);
        notificaciones.save(n);
    }

    private String titulo(TipoNotificacion t) {
        return switch (t) {
            case NUEVA_COTIZACION -> "nueva cotización";
            case MENSAJE_CHAT -> "nuevo mensaje";
            case PAGO_CONFIRMADO -> "pago confirmado";
            case CITA_REPROGRAMADA -> "cita reprogramada";
            case SERVICIO_FINALIZADO -> "servicio finalizado";
            case PAGO_LIBERADO -> "pago liberado";
            case INCIDENTE_REPORTADO -> "incidente reportado";
        };
    }
}