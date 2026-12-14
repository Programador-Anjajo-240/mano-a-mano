package com.manoamano.mano_a_mano.pagos.service;

import com.manoamano.mano_a_mano.contratacion.model.EstadoServicio;
import com.manoamano.mano_a_mano.contratacion.repository.ServicioSolicitadoRepository;
import com.manoamano.mano_a_mano.model.EstadoPago;
import com.manoamano.mano_a_mano.model.TransaccionPago;
import com.manoamano.mano_a_mano.pagos.dto.Billetera;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BilleteraService {

    private final PagoService pagos;
    private final ServicioSolicitadoRepository servicios;

    public BilleteraService(PagoService pagos, ServicioSolicitadoRepository servicios) {
        this.pagos = pagos;
        this.servicios = servicios;
    }

    @Transactional(readOnly = true)
    public Billetera consultar(Long tecnicoUsuarioId) {
        List<TransaccionPago> propios = pagos.listarPorTecnico(tecnicoUsuarioId);
        YearMonth mesActual = YearMonth.now();

        BigDecimal ingresos = propios.stream()
                .filter(p -> p.getEstado() == EstadoPago.LIBERADO)
                .filter(p -> p.getFechaActualizacion() != null
                        && YearMonth.from(p.getFechaActualizacion()).equals(mesActual))
                .map(TransaccionPago::getMontoTecnico)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Billetera.Trabajo> trabajos = propios.stream()
                .map(p -> servicios.findById(p.getServicioId())
                        .filter(s -> s.getEstado() == EstadoServicio.FINALIZADO)
                        .map(s -> new Billetera.Trabajo(
                                s.getId(),
                                s.getCliente() == null ? "-" : s.getCliente().getNombre(),
                                s.getDescripcion(),
                                p.getMontoTecnico(),
                                p.getEstado()))
                        .orElse(null))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Billetera.Trabajo::servicioId).reversed())
                .toList();

        return new Billetera(ingresos, trabajos);
    }
}
