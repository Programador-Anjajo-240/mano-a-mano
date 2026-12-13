package com.manoamano.mano_a_mano.contratacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manoamano.mano_a_mano.contratacion.model.ServicioSolicitado;

public interface ServicioSolicitadoRepository extends JpaRepository<ServicioSolicitado, Long> {
    boolean existsByIdAndClienteId(Long id, Long clienteId);
}