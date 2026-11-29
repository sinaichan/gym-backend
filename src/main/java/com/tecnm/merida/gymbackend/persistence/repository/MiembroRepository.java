package com.tecnm.merida.gymbackend.persistence.repository;

import com.tecnm.merida.gymbackend.persistence.entity.Miembro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MiembroRepository extends JpaRepository<Miembro, Long> {
    Optional<Miembro> findByCorreo(String correo);
}