package com.manoamano.mano_a_mano.comun.config;

import com.manoamano.mano_a_mano.usuarios.repository.NotificacionRepository;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NotificacionesAdvice {

    private final NotificacionRepository notificaciones;
    private final UsuarioRepository usuarios;

    public NotificacionesAdvice(NotificacionRepository notificaciones, UsuarioRepository usuarios) {
        this.notificaciones = notificaciones;
        this.usuarios = usuarios;
    }

    @ModelAttribute("pendientesNotif")
    public Long pendientes(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return 0L;
        }
        return usuarios.findByCorreo(auth.getName())
                .map(u -> notificaciones.countByUsuarioIdAndLeidaFalse(u.getId()))
                .orElse(0L);
    }
}