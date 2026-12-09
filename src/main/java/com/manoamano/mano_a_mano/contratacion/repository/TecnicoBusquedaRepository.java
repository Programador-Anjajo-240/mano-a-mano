package com.manoamano.mano_a_mano.contratacion.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.manoamano.mano_a_mano.usuarios.model.EstadoTecnico;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;

public interface TecnicoBusquedaRepository extends JpaRepository<PerfilTecnico, Long> {

    @Query("select distinct p from CategoriaTecnico ct join ct.perfil p join fetch p.usuario " + "where ct.categoria.id = :categoriaId and p.estado = :estado")
    List<PerfilTecnico> buscarAprobadosPorCategoria(@Param("categoriaId") Long categoriaId,
                                                    @Param("estado") EstadoTecnico estado);
}