package com.manoamano.mano_a_mano.repository;

import com.manoamano.mano_a_mano.model.TicketSoporte;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketSoporteRepository extends JpaRepository<TicketSoporte, Long> {
    List<TicketSoporte> findByUsuarioId(Long usuarioId);
    List<TicketSoporte> findByEstado(String estado);
    boolean existsByServicioIdAndUsuarioIdAndEstado(Long servicioId, Long usuarioId, String estado);
}
