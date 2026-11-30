package com.tecnm.merida.gymbackend.web.controller;

import com.tecnm.merida.gymbackend.persistence.entity.ContratoMembresia;
import com.tecnm.merida.gymbackend.persistence.entity.DetalleContrato;
import com.tecnm.merida.gymbackend.persistence.entity.Miembro;
import com.tecnm.merida.gymbackend.persistence.entity.PlanMembresia;
import com.tecnm.merida.gymbackend.persistence.repository.ContratoMembresiaRepository;
import com.tecnm.merida.gymbackend.persistence.repository.MiembroRepository;
import com.tecnm.merida.gymbackend.persistence.repository.PlanMembresiaRepository;
import com.tecnm.merida.gymbackend.web.dto.ContratoMembresiaRequest;
import com.tecnm.merida.gymbackend.web.dto.ContratoMembresiaResponse;
import com.tecnm.merida.gymbackend.web.dto.DetalleContratoRequest;
import com.tecnm.merida.gymbackend.web.dto.DetalleContratoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/contratos")
@Tag(name = "Membership Contracts", description = "Master-Detail endpoints for membership contracts and contract details")
@SecurityRequirement(name = "bearerAuth")
public class ContratoMembresiaController {

    private final ContratoMembresiaRepository contratoRepository;
    private final MiembroRepository miembroRepository;
    private final PlanMembresiaRepository planRepository;

    public ContratoMembresiaController(
            ContratoMembresiaRepository contratoRepository,
            MiembroRepository miembroRepository,
            PlanMembresiaRepository planRepository
    ) {
        this.contratoRepository = contratoRepository;
        this.miembroRepository = miembroRepository;
        this.planRepository = planRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    @Operation(summary = "List all contracts", description = "Retrieves all master contracts along with their detail lines")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contracts retrieved successfully"),
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Contracts not found")
    })
    public List<ContratoMembresiaResponse> listar() {
        return contratoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    @Operation(summary = "Get contract by ID", description = "Retrieves a master contract and its nested details by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Membership contract found"),
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Membership contract not found")
    })
    public ContratoMembresiaResponse obtenerPorId(
            @Parameter(description = "Contract ID", example = "1") @PathVariable Long id) {
        ContratoMembresia contrato = contratoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership contract not found"));
        return toResponse(contrato);
    }

    @PostMapping
    @Transactional
    @Operation(
            summary = "Create contract (Master-Detail)",
            description = "Creates a membership contract (Master) and persists its nested contract details (Detail) via Cascade"
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Master contract payload with nested details array",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            name = "CreateContractMasterDetailExample",
                            value = """
                                    {
                                      "miembroId": 1,
                                      "fechaInicio": "2026-11-30",
                                      "detalles": [
                                        {
                                          "planMembresiaId": 1,
                                          "cantidad": 1
                                        },
                                        {
                                          "planMembresiaId": 2,
                                          "cantidad": 2
                                        }
                                      ]
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "201", description = "Membership contract and details created successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Member or membership plan not found")
    })
    public ResponseEntity<ContratoMembresiaResponse> crear(@Valid @RequestBody ContratoMembresiaRequest request) {
        Miembro miembro = miembroRepository.findById(request.miembroId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));

        ContratoMembresia contrato = new ContratoMembresia();
        contrato.setMiembro(miembro);
        contrato.setFechaInicio(request.fechaInicio() != null ? request.fechaInicio() : LocalDate.now());
        contrato.setEstado("ACTIVO");

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleContratoRequest item : request.detalles()) {
            PlanMembresia plan = planRepository.findById(item.planMembresiaId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Membership plan not found: " + item.planMembresiaId()
                    ));

            BigDecimal precioUnitario = plan.getPrecio();
            BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(item.cantidad()));

            DetalleContrato detalle = new DetalleContrato();
            detalle.setPlanMembresia(plan);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotal);

            contrato.agregarDetalle(detalle);
            total = total.add(subtotal);
        }

        contrato.setTotal(total);

        ContratoMembresia guardado = contratoRepository.save(contrato);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardado));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    @Operation(summary = "Delete contract", description = "Deletes a membership contract and its cascaded details by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Membership contract not found")
    })
    public void eliminar(@Parameter(description = "Contract ID", example = "1") @PathVariable Long id) {
        if (!contratoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership contract not found");
        }
        contratoRepository.deleteById(id);
    }

    private ContratoMembresiaResponse toResponse(ContratoMembresia c) {
        List<DetalleContratoResponse> detallesDto = c.getDetalles().stream()
                .map(d -> new DetalleContratoResponse(
                        d.getId(),
                        d.getPlanMembresia().getId(),
                        d.getPlanMembresia().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()
                ))
                .toList();

        return new ContratoMembresiaResponse(
                c.getId(),
                c.getMiembro().getId(),
                c.getMiembro().getNombre(),
                c.getFechaInicio(),
                c.getEstado(),
                c.getTotal(),
                detallesDto
        );
    }
}