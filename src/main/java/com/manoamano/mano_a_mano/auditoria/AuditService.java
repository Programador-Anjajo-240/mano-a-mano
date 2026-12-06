package com.manoamano.mano_a_mano.auditoria;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    // REQUIRES_NEW: el log se guarda aunque la transaccion principal falle y haga rollback
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(TipoEvento tipo, String usuario, String detalle, String ip) {
        if (detalle != null && detalle.length() > 1000) {
            detalle = detalle.substring(0, 1000);
        }
        repository.save(new AuditLog(tipo, usuario, detalle, ip));
    }

    @Transactional(readOnly = true)
    public List<AuditLog> ultimos() {
        return repository.findTop100ByOrderByFechaDesc();
    }
}