package com.manoamano.mano_a_mano.auditoria;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

@Component
public class AuthAuditListener {

    private final AuditService auditService;

    public AuthAuditListener(AuditService auditService) {
        this.auditService = auditService;
    }

    @EventListener
    public void onLoginFallido(AuthenticationFailureBadCredentialsEvent event) {
        try {
            Authentication auth = event.getAuthentication();
            auditService.registrar(TipoEvento.LOGIN_FALLIDO, auth.getName(), "Credenciales incorrectas", obtenerIp(auth));
        } catch (Exception e) {
            // la auditoria nunca debe tumbar el login
        }
    }

    private String obtenerIp(Authentication auth) {
        if (auth.getDetails() instanceof WebAuthenticationDetails detalles) {
            return detalles.getRemoteAddress();
        }
        return null;
    }
}