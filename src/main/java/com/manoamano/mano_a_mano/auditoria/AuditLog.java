package com.manoamano.mano_a_mano.auditoria;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoEvento tipo;

    @Column(length = 150)
    private String usuario;

    @Column(length = 1000)
    private String detalle;

    @Column(length = 45)
    private String ip;

    protected AuditLog() {
    }

    public AuditLog(TipoEvento tipo, String usuario, String detalle, String ip) {
        this.fecha = LocalDateTime.now();
        this.tipo = tipo;
        this.usuario = usuario;
        this.detalle = detalle;
        this.ip = ip;
    }

    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public TipoEvento getTipo() { return tipo; }
    public String getUsuario() { return usuario; }
    public String getDetalle() { return detalle; }
    public String getIp() { return ip; }
}