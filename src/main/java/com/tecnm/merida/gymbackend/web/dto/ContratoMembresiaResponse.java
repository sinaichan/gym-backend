package com.tecnm.merida.gymbackend.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ContratoMembresiaResponse(
        Long id,
        Long miembroId,
        String miembroNombre,
        LocalDate fechaInicio,
        String estado,
        BigDecimal total,
        List<DetalleContratoResponse> detalles
) {}