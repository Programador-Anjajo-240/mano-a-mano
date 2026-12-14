package com.manoamano.mano_a_mano.pagos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.manoamano.mano_a_mano.model.TransaccionPago;
import com.manoamano.mano_a_mano.pagos.service.HistorialPdfService;
import com.manoamano.mano_a_mano.pagos.service.HistorialService;
import com.manoamano.mano_a_mano.repository.TransaccionPagoRepository;
import com.manoamano.mano_a_mano.usuarios.model.Rol;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

class HistorialServiceTest {

    private final TransaccionPagoRepository transacciones = mock(TransaccionPagoRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final HistorialService servicio = new HistorialService(transacciones, usuarios);

    private Usuario usuario(Long id, String nombre, String rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre(nombre);
        u.setRol(new Rol(null, rol));
        return u;
    }

    @Test
    void clienteVeAlTecnicoComoContraparteYGeneraPdf() {
        TransaccionPago pago = new TransaccionPago();
        pago.setServicioId(7L);
        pago.setClienteId(1L);
        pago.setTecnicoId(2L);
        pago.setMontoTotal(new BigDecimal("150000"));
        when(transacciones.findByClienteId(1L)).thenReturn(List.of(pago));
        when(usuarios.findById(2L)).thenReturn(Optional.of(usuario(2L, "Tecnico Uno", "TECNICO")));

        var lista = servicio.listar(usuario(1L, "Cliente", "CLIENTE"));
        byte[] pdf = new HistorialPdfService().generar("Cliente", lista);

        assertEquals("Tecnico Uno", lista.get(0).contraparte());
        assertEquals(7L, lista.get(0).servicioId());
        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    void administradorNoTieneHistorial() {
        assertThrows(AccessDeniedException.class,
                () -> servicio.listar(usuario(3L, "Admin", "ADMINISTRADOR")));
    }
}
