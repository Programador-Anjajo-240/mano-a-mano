package com.manoamano.mano_a_mano.pagos.controller;

import com.manoamano.mano_a_mano.pagos.service.SandboxPasarelaService;
import com.manoamano.mano_a_mano.pagos.service.SandboxPasarelaService.IntencionSandbox;
import com.manoamano.mano_a_mano.pagos.service.SandboxPasarelaService.ResultadoSimulacionSandbox;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/pagos/sandbox")
public class PasarelaSandboxController {

    private final SandboxPasarelaService sandboxPasarelaService;

    public PasarelaSandboxController(SandboxPasarelaService sandboxPasarelaService) {
        this.sandboxPasarelaService = sandboxPasarelaService;
    }

    public record CrearIntencionSandboxRequest(
            Long servicioId,
            Long clienteId,
            Long tecnicoId,
            BigDecimal montoTotal
    ) {}

    @PostMapping("/intenciones")
    public ResponseEntity<IntencionSandbox> crearIntencion(@RequestBody CrearIntencionSandboxRequest request) {
        IntencionSandbox creada = sandboxPasarelaService.crearIntencion(
                request.servicioId(),
                request.clienteId(),
                request.tecnicoId(),
                request.montoTotal()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping("/intenciones/{referencia}")
    public ResponseEntity<IntencionSandbox> consultarIntencion(@PathVariable String referencia) {
        return ResponseEntity.ok(sandboxPasarelaService.obtenerIntencion(referencia));
    }

    @PostMapping("/intenciones/{referencia}/confirmar")
    public ResponseEntity<ResultadoSimulacionSandbox> confirmar(@PathVariable String referencia) {
        return ResponseEntity.ok(sandboxPasarelaService.confirmarPago(referencia));
    }

    @PostMapping("/intenciones/{referencia}/rechazar")
    public ResponseEntity<ResultadoSimulacionSandbox> rechazar(@PathVariable String referencia) {
        return ResponseEntity.ok(sandboxPasarelaService.rechazarPago(referencia));
    }
}
