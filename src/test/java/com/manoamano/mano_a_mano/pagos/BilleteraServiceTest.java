package com.manoamano.mano_a_mano.pagos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.manoamano.mano_a_mano.contratacion.model.EstadoServicio;
import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import com.manoamano.mano_a_mano.contratacion.repository.ServicioSolicitadoRepository;
import com.manoamano.mano_a_mano.model.EstadoPago;
import com.manoamano.mano_a_mano.model.TransaccionPago;
import com.manoamano.mano_a_mano.pagos.service.BilleteraService;
import com.manoamano.mano_a_mano.pagos.service.PagoService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BilleteraServiceTest {

    private final PagoService pagos = mock(PagoService.class);
    private final ServicioSolicitadoRepository servicios = mock(ServicioSolicitadoRepository.class);
    private final BilleteraService billetera = new BilleteraService(pagos, servicios);

    private TransaccionPago pago(Long servicioId, String neto, LocalDateTime fecha) {
        TransaccionPago p = mock(TransaccionPago.class);
        when(p.getServicioId()).thenReturn(servicioId);
        when(p.getMontoTecnico()).thenReturn(new BigDecimal(neto));
        when(p.getEstado()).thenReturn(EstadoPago.LIBERADO);
        when(p.getFechaActualizacion()).thenReturn(fecha);
        return p;
    }

    @Test
    void sumaSoloElMesActualYListaLosCompletados() {
        TransaccionPago actual = pago(1L, "90000", LocalDateTime.now());
        TransaccionPago anterior = pago(2L, "50000", LocalDateTime.now().minusMonths(2));
        ServicioSolicitado terminado = mock(ServicioSolicitado.class);
        when(terminado.getId()).thenReturn(1L);
        when(terminado.getEstado()).thenReturn(EstadoServicio.FINALIZADO);
        when(pagos.listarPorTecnico(7L)).thenReturn(List.of(actual, anterior));
        when(servicios.findById(1L)).thenReturn(Optional.of(terminado));

        var resultado = billetera.consultar(7L);

        assertEquals(new BigDecimal("90000"), resultado.ingresosMes());
        assertEquals(1, resultado.trabajos().size());
    }

    @Test
    void sinServiciosMuestraCeros() {
        when(pagos.listarPorTecnico(7L)).thenReturn(List.of());

        var resultado = billetera.consultar(7L);

        assertEquals(BigDecimal.ZERO, resultado.ingresosMes());
        assertTrue(resultado.trabajos().isEmpty());
    }
}
