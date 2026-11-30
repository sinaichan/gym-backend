package com.tecnm.merida.gymbackend.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record ContratoMembresiaRequest(
        @NotNull Long miembroId,
        LocalDate fechaInicio,
        @NotEmpty @Valid List<DetalleContratoRequest> detalles
) {}