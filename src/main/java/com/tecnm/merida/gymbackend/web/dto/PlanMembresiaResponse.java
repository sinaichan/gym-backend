package com.tecnm.merida.gymbackend.web.dto;

import java.math.BigDecimal;

public record PlanMembresiaResponse(
        Long id,
        String nombre,
        String descripcion,
        Integer duracionDias,
        BigDecimal precio
) {}
