package com.manoamano.mano_a_mano.contratacion.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manoamano.mano_a_mano.contratacion.dto.CotizacionForm;
import com.manoamano.mano_a_mano.contratacion.dto.ServicioForm;
import com.manoamano.mano_a_mano.contratacion.model.Cotizacion;
import com.manoamano.mano_a_mano.contratacion.model.EstadoServicio;
import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import com.manoamano.mano_a_mano.contratacion.repository.CotizacionRepository;
import com.manoamano.mano_a_mano.contratacion.repository.ServicioSolicitadoRepository;
import com.manoamano.mano_a_mano.pagos.service.PagoService;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.PerfilTecnicoRepository;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;

@Service
public class ContratacionService {

    private final ServicioSolicitadoRepository servicioRepository;
    private final CotizacionRepository cotizacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final PerfilTecnicoRepository perfilTecnicoRepository;
    private final PagoService pagoService;

    public ContratacionService(ServicioSolicitadoRepository servicioRepository,
                               CotizacionRepository cotizacionRepository,
                               UsuarioRepository usuarioRepository,
                               PerfilTecnicoRepository perfilTecnicoRepository,
                               PagoService pagoService) {
        this.servicioRepository = servicioRepository;
        this.cotizacionRepository = cotizacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.perfilTecnicoRepository = perfilTecnicoRepository;
        this.pagoService = pagoService;
    }

    @Transactional
    public ServicioSolicitado crearServicio(ServicioForm form, Long clienteId) {
        Usuario cliente = usuarioRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado: " + clienteId));

        ServicioSolicitado servicio =
                new ServicioSolicitado(form.getDescripcion(), form.getUbicacion(), cliente);
        return servicioRepository.save(servicio);
    }

    @Transactional
    public ServicioSolicitado crearServicio(ServicioForm form) {
        ServicioSolicitado servicio =
                new ServicioSolicitado(form.getDescripcion(), form.getUbicacion());
        return servicioRepository.save(servicio);
    }

    @Transactional(readOnly = true)
    public ServicioSolicitado buscarPorId(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Cotizacion buscarCotizacion(Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cotización no encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public List<Cotizacion> listarCotizaciones(Long servicioId) {
        return cotizacionRepository.findByServicioId(servicioId);
    }

    @Transactional
    public Cotizacion pedirCotizacion(Long servicioId, Long perfilTecnicoId) {
        ServicioSolicitado servicio = buscarPorId(servicioId);
        if (servicio.getEstado() != EstadoServicio.SOLICITADO
                && servicio.getEstado() != EstadoServicio.COTIZADO) {
            throw new IllegalStateException("Este servicio ya no admite nuevas cotizaciones");
        }

        PerfilTecnico tecnico = perfilTecnicoRepository.findById(perfilTecnicoId)
                .orElseThrow(() -> new IllegalArgumentException("Técnico no encontrado: " + perfilTecnicoId));

        return cotizacionRepository.save(new Cotizacion(servicio, tecnico));
    }

    @Transactional
    public Cotizacion pedirCotizacion(Long servicioId) {
        ServicioSolicitado servicio = buscarPorId(servicioId);
        if (servicio.getEstado() != EstadoServicio.SOLICITADO
                && servicio.getEstado() != EstadoServicio.COTIZADO) {
            throw new IllegalStateException("Este servicio ya no admite nuevas cotizaciones");
        }
        return cotizacionRepository.save(new Cotizacion(servicio));
    }

    @Transactional
    public Long responderCotizacion(Long cotizacionId, CotizacionForm form) {
        Cotizacion cotizacion = buscarCotizacion(cotizacionId);
        cotizacion.responder(form.getManoDeObra(), form.getMateriales());

        ServicioSolicitado servicio = cotizacion.getServicio();
        if (servicio.getEstado() == EstadoServicio.SOLICITADO) {
            servicio.cambiarEstado(EstadoServicio.COTIZADO);
        }
        return servicio.getId();
    }

    @Transactional
    public Long aceptarCotizacion(Long cotizacionId) {
        Cotizacion elegida = buscarCotizacion(cotizacionId);
        ServicioSolicitado servicio = elegida.getServicio();

        elegida.aceptar();
        servicio.cambiarEstado(EstadoServicio.CONTRATADO);

        for (Cotizacion otra : cotizacionRepository.findByServicioId(servicio.getId())) {
            if (!otra.getId().equals(elegida.getId())) {
                otra.rechazar();
            }
        }

        if (servicio.getCliente() != null && elegida.getTecnico() != null) {
            Long clienteId = servicio.getCliente().getId();
            // Si PagoService espera el ID de Usuario del técnico, usa elegida.getTecnico().getUsuario().getId();
            // si espera el ID de PerfilTecnico, usa elegida.getTecnico().getId().
            Long tecnicoId = elegida.getTecnico().getUsuario() != null
                    ? elegida.getTecnico().getUsuario().getId()
                    : elegida.getTecnico().getId();
            BigDecimal montoTotal = elegida.getTotal();
            String referencia = "CONTR-" + servicio.getId() + "-" + UUID.randomUUID().toString().substring(0, 8);

            pagoService.retenerPago(servicio.getId(), clienteId, tecnicoId, montoTotal, referencia);
        }

        return servicio.getId();
    }

    @Transactional
    public Long rechazarCotizacion(Long cotizacionId) {
        Cotizacion cotizacion = buscarCotizacion(cotizacionId);
        cotizacion.rechazar();
        return cotizacion.getServicio().getId();
    }
}