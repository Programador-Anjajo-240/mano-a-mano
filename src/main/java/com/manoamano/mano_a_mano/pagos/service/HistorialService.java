package com.manoamano.mano_a_mano.pagos.service;

import com.manoamano.mano_a_mano.model.TransaccionPago;
import com.manoamano.mano_a_mano.pagos.dto.MovimientoHistorial;
import com.manoamano.mano_a_mano.repository.TransaccionPagoRepository;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistorialService {

    private final TransaccionPagoRepository transacciones;
    private final UsuarioRepository usuarios;

    public HistorialService(TransaccionPagoRepository transacciones, UsuarioRepository usuarios) {
        this.transacciones = transacciones;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<MovimientoHistorial> listar(Usuario usuario) {
        String rol = usuario.getRol().getNombre();
        boolean esCliente = rol.equals("CLIENTE");
        if (!esCliente && !rol.equals("TECNICO")) {
            throw new AccessDeniedException("El historial es solo para clientes y tecnicos");
        }

        List<TransaccionPago> pagos = esCliente
                ? transacciones.findByClienteId(usuario.getId())
                : transacciones.findByTecnicoId(usuario.getId());

        return pagos.stream()
                .map(p -> new MovimientoHistorial(
                        p.getServicioId(),
                        nombreDe(esCliente ? p.getTecnicoId() : p.getClienteId()),
                        p.getFechaCreacion(),
                        p.getMontoTotal(),
                        p.getEstado()))
                .sorted(Comparator.comparing(MovimientoHistorial::fecha,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private String nombreDe(Long usuarioId) {
        return usuarios.findById(usuarioId).map(Usuario::getNombre).orElse("Usuario no disponible");
    }
}
