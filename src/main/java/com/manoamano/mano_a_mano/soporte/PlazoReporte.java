package com.manoamano.mano_a_mano.soporte;

import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;
import java.time.LocalDateTime;

public final class PlazoReporte {

    private static final int DIAS = 30;

    private PlazoReporte() {
    }

    public static void exigir(ServicioSolicitado servicio) {
        LocalDateTime referencia = servicio.getFechaFinalizacion() != null
                ? servicio.getFechaFinalizacion()
                : servicio.getFechaCreacion();
        if (referencia != null && referencia.isBefore(LocalDateTime.now().minusDays(DIAS))) {
            throw new IllegalStateException("No se pueden reportar servicios de mas de " + DIAS + " dias");
        }
    }
}
