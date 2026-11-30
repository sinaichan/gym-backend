package com.tecnm.merida.gymbackend.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DetalleContratoRequest(
        @NotNull Long planMembresiaId,
        @NotNull @Min(1) Integer cantidad
) {}