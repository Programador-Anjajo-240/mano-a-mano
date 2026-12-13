package com.manoamano.mano_a_mano.chat;

import java.util.EnumSet;
import java.util.Set;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manoamano.mano_a_mano.contratacion.model.EstadoCotizacion;
import com.manoamano.mano_a_mano.contratacion.model.EstadoServicio;
import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import com.manoamano.mano_a_mano.contratacion.repository.CotizacionRepository;
import com.manoamano.mano_a_mano.contratacion.repository.ServicioSolicitadoRepository;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;

/** Decide quien puede entrar a la sala de chat de un servicio (una sala por servicio activo). */
@Service
public class ChatAccesoService {

    private static final Set<EstadoServicio> ESTADOS_ACTIVOS = EnumSet.of(
            EstadoServicio.COTIZADO,
            EstadoServicio.CONTRATADO,
            EstadoServicio.PROGRAMADO,
            EstadoServicio.EN_EJECUCION);

    private final UsuarioRepository usuarios;
    private final ServicioSolicitadoRepository servicios;
    private final CotizacionRepository cotizaciones;

    public ChatAccesoService(UsuarioRepository usuarios, ServicioSolicitadoRepository servicios,
                             CotizacionRepository cotizaciones) {
        this.usuarios = usuarios;
        this.servicios = servicios;
        this.cotizaciones = cotizaciones;
    }

    /** Devuelve el usuario si puede usar la sala; si no, lanza AccessDeniedException. */
    @Transactional(readOnly = true)
    public Usuario verificar(Long servicioId, String correo) {
        Usuario usuario = usuarios.findByCorreo(correo)
                .orElseThrow(() -> new AccessDeniedException("Usuario no encontrado"));
        ServicioSolicitado servicio = servicios.findById(servicioId)
                .orElseThrow(() -> new AccessDeniedException("El servicio no existe"));

        if (!ESTADOS_ACTIVOS.contains(servicio.getEstado())) {
            throw new AccessDeniedException("El chat solo esta disponible mientras el servicio esta activo");
        }

        boolean esCliente = servicios.existsByIdAndClienteId(servicioId, usuario.getId());
        boolean esTecnico = cotizaciones.existsByServicioIdAndTecnicoUsuarioIdAndEstadoNot(
                servicioId, usuario.getId(), EstadoCotizacion.RECHAZADA);
        if (!esCliente && !esTecnico) {
            throw new AccessDeniedException("No participas en este servicio");
        }
        return usuario;
    }
}