package com.manoamano.mano_a_mano.pagos.dto;

import com.manoamano.mano_a_mano.model.EstadoPago;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record MovimientoHistorial(Long servicioId, String contraparte, LocalDateTime fecha,
                                  BigDecimal costo, EstadoPago estado) {

    public String fechaTexto() {
        return fecha == null ? "-" : fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String costoTexto() {
        return NumberFormat.getCurrencyInstance(Locale.of("es", "CO")).format(costo);
    }
}
