package com.manoamano.mano_a_mano.contratacion.service;


import java.util.List;
import java.util.UUID;
import java.util.Set;
import java.util.stream.Collectors;
import com.manoamano.mano_a_mano.contratacion.repository.TecnicoBusquedaRepository;
import com.manoamano.mano_a_mano.usuarios.model.CategoriaServicio;
import com.manoamano.mano_a_mano.usuarios.repository.CategoriaServicioRepository;

import org.springframework.security.access.AccessDeniedException;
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
import com.manoamano.mano_a_mano.usuarios.model.EstadoTecnico;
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
    private final CategoriaServicioRepository categoriaRepository;
    private final TecnicoBusquedaRepository busquedaRepository;

    public ContratacionService(ServicioSolicitadoRepository servicioRepository,
                                CotizacionRepository cotizacionRepository,
                                UsuarioRepository usuarioRepository,
                                PerfilTecnicoRepository perfilTecnicoRepository,
                                PagoService pagoService,
                                CategoriaServicioRepository categoriaRepository,
                                TecnicoBusquedaRepository busquedaRepository ) {
        this.servicioRepository = servicioRepository;
        this.cotizacionRepository = cotizacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.perfilTecnicoRepository = perfilTecnicoRepository;
        this.pagoService = pagoService;
        this.categoriaRepository= categoriaRepository;
        this.busquedaRepository= busquedaRepository;
    }

    // ---------- Cliente ----------

        @Transactional
    public ServicioSolicitado crearServicio(ServicioForm form, Long clienteId) {
        Usuario cliente = usuarioRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado: " + clienteId));
        CategoriaServicio categoria = categoriaRepository.findById(form.getCategoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));

                

        ServicioSolicitado servicio =
                new ServicioSolicitado(form.getDescripcion(), form.getUbicacion(), cliente);
        servicio.asignarCategoria(categoria);
        return servicioRepository.save(servicio);
    }
        @Transactional(readOnly = true)
    public List<CategoriaServicio> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<PerfilTecnico> tecnicosDisponibles(ServicioSolicitado servicio) {
        if (servicio.getCategoria() == null) {
            return List.of();
        }
        Set<Long> yaPedidos = cotizacionRepository.findByServicioId(servicio.getId()).stream()
                .filter(c -> c.getTecnico() != null)
                .map(c -> c.getTecnico().getId())
                .collect(Collectors.toSet());
        return busquedaRepository
                .buscarAprobadosPorCategoria(servicio.getCategoria().getId(), EstadoTecnico.APROBADO)
                .stream()
                .filter(t -> !yaPedidos.contains(t.getId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicioSolicitado buscarServicioDelCliente(Long servicioId, Long clienteId) {
        ServicioSolicitado servicio = servicioRepository.findById(servicioId)
                .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado: " + servicioId));
        verificarDueno(servicio, clienteId);
        return servicio;
    }

    @Transactional(readOnly = true)
    public List<Cotizacion> listarCotizaciones(Long servicioId) {
        return cotizacionRepository.findByServicioId(servicioId);
    }

    @Transactional
    public Cotizacion pedirCotizacion(Long servicioId, Long perfilTecnicoId, Long clienteId) {
        ServicioSolicitado servicio = buscarServicioDelCliente(servicioId, clienteId);
        if (servicio.getEstado() != EstadoServicio.SOLICITADO
                && servicio.getEstado() != EstadoServicio.COTIZADO) {
            throw new IllegalStateException("Este servicio ya no admite nuevas cotizaciones");
        }

        PerfilTecnico tecnico = perfilTecnicoRepository.findById(perfilTecnicoId)
                .orElseThrow(() -> new IllegalArgumentException("Técnico no encontrado: " + perfilTecnicoId));
        if (tecnico.getEstado() != EstadoTecnico.APROBADO) {
            throw new IllegalStateException("Ese técnico aún no está aprobado");
        }
        if (cotizacionRepository.existsByServicioIdAndTecnicoId(servicioId, perfilTecnicoId)) {
            throw new IllegalStateException("Ya pediste cotización a este técnico");
        }
        return cotizacionRepository.save(new Cotizacion(servicio, tecnico));
    }

    @Transactional
    public Long aceptarCotizacion(Long cotizacionId, Long clienteId) {
        Cotizacion elegida = buscarCotizacion(cotizacionId);
        ServicioSolicitado servicio = elegida.getServicio();
        verificarDueno(servicio, clienteId);

        elegida.aceptar();
        servicio.cambiarEstado(EstadoServicio.CONTRATADO);

        for (Cotizacion otra : cotizacionRepository.findByServicioId(servicio.getId())) {
            if (!otra.getId().equals(elegida.getId())) {
                otra.rechazar();
            }
        }

        Long tecnicoUsuarioId = elegida.getTecnico().getUsuario().getId();
        String referencia = "CONTR-" + servicio.getId() + "-" + UUID.randomUUID().toString().substring(0, 8);
        pagoService.retenerPago(servicio.getId(), clienteId, tecnicoUsuarioId, elegida.getTotal(), referencia);

        return servicio.getId();
    }

    @Transactional
    public Long rechazarCotizacion(Long cotizacionId, Long clienteId) {
        Cotizacion cotizacion = buscarCotizacion(cotizacionId);
        verificarDueno(cotizacion.getServicio(), clienteId);
        cotizacion.rechazar();
        return cotizacion.getServicio().getId();
    }

    // ---------- Técnico ----------

    @Transactional(readOnly = true)
    public List<Cotizacion> cotizacionesDelTecnico(Long usuarioId) {
        return cotizacionRepository.findByTecnicoUsuarioId(usuarioId);
    }

    @Transactional(readOnly = true)
    public Cotizacion buscarCotizacionDelTecnico(Long cotizacionId, Long usuarioId) {
        Cotizacion cotizacion = buscarCotizacion(cotizacionId);
        if (cotizacion.getTecnico() == null
                || !cotizacion.getTecnico().getUsuario().getId().equals(usuarioId)) {
            throw new AccessDeniedException("Esta cotización no es tuya");
        }
        return cotizacion;
    }

    @Transactional
    public void responderCotizacion(Long cotizacionId, Long usuarioId, CotizacionForm form) {
        Cotizacion cotizacion = buscarCotizacionDelTecnico(cotizacionId, usuarioId);
        if (form.getManoDeObra().add(form.getMateriales()).signum() <= 0) {
            throw new IllegalStateException("El total de la cotización debe ser mayor a cero");
        }
        cotizacion.responder(form.getManoDeObra(), form.getMateriales());

        ServicioSolicitado servicio = cotizacion.getServicio();
        if (servicio.getEstado() == EstadoServicio.SOLICITADO) {
            servicio.cambiarEstado(EstadoServicio.COTIZADO);
        }
    }

    // ---------- Internos ----------

    private Cotizacion buscarCotizacion(Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cotización no encontrada: " + id));
    }

    private void verificarDueno(ServicioSolicitado servicio, Long clienteId) {
        if (servicio.getCliente() == null || !servicio.getCliente().getId().equals(clienteId)) {
            throw new AccessDeniedException("Este servicio no te pertenece");
        }
    }
}