package com.manoamano.mano_a_mano.usuarios.repository;

import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PerfilTecnicoRepository extends JpaRepository<PerfilTecnico, Long> {
    Optional<PerfilTecnico> findByUsuarioId(Long usuarioId);
}