package com.manoamano.mano_a_mano.usuarios.repository;

import com.manoamano.mano_a_mano.usuarios.model.CategoriaTecnico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaTecnicoRepository extends JpaRepository<CategoriaTecnico, Long> {
    List<CategoriaTecnico> findByPerfilId(Long perfilId);
}