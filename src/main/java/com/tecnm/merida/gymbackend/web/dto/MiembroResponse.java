package com.tecnm.merida.gymbackend.web.dto;

import java.time.LocalDate;

public record MiembroResponse(
        Long id,
        String nombre,
        String correo,
        LocalDate fechaRegistro,
        Boolean activo
) {}