package com.manoamano.mano_a_mano.contratacion.model;

import java.time.LocalDateTime;

import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.model.CategoriaServicio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "servicio_solicitado")
public class ServicioSolicitado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(nullable = false)
    private String ubicacion;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "categoria_id")
    private CategoriaServicio categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoServicio estado = EstadoServicio.SOLICITADO;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cliente_id")
    private Usuario cliente;

    @Column(name = "fecha_finalizacion")
    private LocalDateTime fechaFinalizacion;

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @Column(name = "incidente_reportado", nullable = false)
    private boolean incidenteReportado = false;

    protected ServicioSolicitado() {
    }

    public ServicioSolicitado(String descripcion, String ubicacion) {
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
    }

    public ServicioSolicitado(String descripcion, String ubicacion, Usuario cliente) {
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.cliente = cliente;
    }

    public void cambiarEstado(EstadoServicio nuevoEstado) {
        if (!estado.puedePasarA(nuevoEstado)) {
            throw new IllegalStateException(
                "No se puede pasar de " + estado + " a " + nuevoEstado);
        }
        this.estado = nuevoEstado;
    }

    public void marcarFinalizado() {
        cambiarEstado(EstadoServicio.FINALIZADO);
        this.fechaFinalizacion = LocalDateTime.now();
    }

    public void aprobarPorCliente() {
        exigirPendienteDeDecision();
        this.fechaAprobacion = LocalDateTime.now();
    }

    public void registrarIncidente() {
        exigirPendienteDeDecision();
        this.incidenteReportado = true;
    }

    private void exigirPendienteDeDecision() {
        if (estado != EstadoServicio.FINALIZADO) {
            throw new IllegalStateException("Solo se puede decidir sobre un servicio finalizado");
        }
        if (fechaAprobacion != null) {
            throw new IllegalStateException("Este servicio ya fue aprobado");
        }
        if (incidenteReportado) {
            throw new IllegalStateException("Este servicio ya tiene un incidente reportado");
        }
    }

    public LocalDateTime getFechaFinalizacion() {
        return fechaFinalizacion;
    }

    public LocalDateTime getFechaAprobacion() {
        return fechaAprobacion;
    }

    public boolean isIncidenteReportado() {
        return incidenteReportado;
    }

    public void asignarCliente(Usuario cliente) {
        this.cliente = cliente;
    }

    public Long getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public EstadoServicio getEstado() {
        return estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public Usuario getCliente() {
        return cliente;
    }
    public void asignarCategoria(CategoriaServicio categoria) {
    this.categoria = categoria;
}

public CategoriaServicio getCategoria() {
    return categoria;
}
}