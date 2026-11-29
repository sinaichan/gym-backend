package com.tecnm.merida.gymbackend.persistence.repository;

import com.tecnm.merida.gymbackend.persistence.entity.DetalleContrato;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleContratoRepository extends JpaRepository<DetalleContrato, Long> {
}