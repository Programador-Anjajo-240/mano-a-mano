package com.manoamano.mano_a_mano.pagos.dto;

import com.manoamano.mano_a_mano.model.EstadoPago;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public record Billetera(BigDecimal ingresosMes, List<Trabajo> trabajos) {

    public record Trabajo(Long servicioId, String cliente, String descripcion,
                          BigDecimal neto, EstadoPago estadoPago) {

        public String netoTexto() {
            return pesos(neto);
        }
    }

    public String ingresosMesTexto() {
        return pesos(ingresosMes);
    }

    private static String pesos(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.of("es", "CO")).format(valor);
    }
}
