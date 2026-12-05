package com.manoamano.mano_a_mano.pagos.service;

import com.manoamano.mano_a_mano.model.TransaccionPago;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SandboxPasarelaService {

    public record IntencionSandbox(
            String referenciaSandbox,
            Long servicioId,
            Long clienteId,
            Long tecnicoId,
            BigDecimal montoTotal,
            BigDecimal comisionEstimada,
            BigDecimal netoTecnicoEstimado,
            String estadoSandbox
    ) {}

    public record ResultadoSimulacionSandbox(
            String referenciaSandbox,
            String estadoSandbox,
            String mensaje,
            TransaccionPago transaccion
    ) {}

    private final PagoService pagoService;
    private final Map<String, IntencionSandbox> intenciones = new ConcurrentHashMap<>();

    public SandboxPasarelaService(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    public IntencionSandbox crearIntencion(Long servicioId, Long clienteId, Long tecnicoId, BigDecimal montoTotal) {
        if (servicioId == null || clienteId == null || tecnicoId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "servicioId, clienteId y tecnicoId son obligatorios");
        }
        if (montoTotal == null || montoTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El montoTotal debe ser mayor a cero");
        }

        BigDecimal montoNormalizado = montoTotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal comision = montoNormalizado.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netoTecnico = montoNormalizado.subtract(comision).setScale(2, RoundingMode.HALF_UP);
        String referencia = "SBX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        IntencionSandbox intencion = new IntencionSandbox(
                referencia,
                servicioId,
                clienteId,
                tecnicoId,
                montoNormalizado,
                comision,
                netoTecnico,
                "PENDIENTE"
        );
        intenciones.put(referencia, intencion);
        return intencion;
    }

    public ResultadoSimulacionSandbox confirmarPago(String referenciaSandbox) {
        IntencionSandbox intencion = obtenerIntencion(referenciaSandbox);
        TransaccionPago retenida = pagoService.retenerPago(
                intencion.servicioId(),
                intencion.clienteId(),
                intencion.tecnicoId(),
                intencion.montoTotal(),
                intencion.referenciaSandbox()
        );
        IntencionSandbox aprobada = new IntencionSandbox(
                intencion.referenciaSandbox(),
                intencion.servicioId(),
                intencion.clienteId(),
                intencion.tecnicoId(),
                intencion.montoTotal(),
                intencion.comisionEstimada(),
                intencion.netoTecnicoEstimado(),
                "APROBADA"
        );
        intenciones.put(referenciaSandbox, aprobada);
        return new ResultadoSimulacionSandbox(
                referenciaSandbox,
                "APROBADA",
                "Pago sandbox aprobado y retenido en plataforma",
                retenida
        );
    }

    public ResultadoSimulacionSandbox rechazarPago(String referenciaSandbox) {
        IntencionSandbox intencion = obtenerIntencion(referenciaSandbox);
        IntencionSandbox rechazada = new IntencionSandbox(
                intencion.referenciaSandbox(),
                intencion.servicioId(),
                intencion.clienteId(),
                intencion.tecnicoId(),
                intencion.montoTotal(),
                intencion.comisionEstimada(),
                intencion.netoTecnicoEstimado(),
                "RECHAZADA"
        );
        intenciones.put(referenciaSandbox, rechazada);
        return new ResultadoSimulacionSandbox(
                referenciaSandbox,
                "RECHAZADA",
                "Pago sandbox rechazado; no se registra transaccion retenida",
                null
        );
    }

    public IntencionSandbox obtenerIntencion(String referenciaSandbox) {
        IntencionSandbox intencion = intenciones.get(referenciaSandbox);
        if (intencion == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe intencion sandbox con referencia: " + referenciaSandbox);
        }
        return intencion;
    }
}
