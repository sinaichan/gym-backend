package com.tecnm.merida.gymbackend.web.dto;

import java.math.BigDecimal;

public record DetalleContratoResponse(
        Long id,
        Long planMembresiaId,
        String planNombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {}