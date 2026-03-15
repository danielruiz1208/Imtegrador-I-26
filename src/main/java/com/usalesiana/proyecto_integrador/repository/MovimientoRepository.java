package com.usalesiana.proyecto_integrador.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.usalesiana.proyecto_integrador.model.MovimientoBancario;

@Repository
public interface MovimientoRepository extends JpaRepository<MovimientoBancario, Long> {
    List<MovimientoBancario> findByUsuarioIdOrderByFechaMovimientoDesc(Long usuarioId);
}
