package com.tecnm.merida.gymbackend.web.controller;

import com.tecnm.merida.gymbackend.persistence.entity.PlanMembresia;
import com.tecnm.merida.gymbackend.persistence.repository.PlanMembresiaRepository;
import com.tecnm.merida.gymbackend.web.dto.PlanMembresiaRequest;
import com.tecnm.merida.gymbackend.web.dto.PlanMembresiaResponse;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/planes")
@Tag(name = "Membership Plans", description = "Endpoints for managing gym membership plans")
@SecurityRequirement(name = "bearerAuth")
public class PlanMembresiaController {

    private final PlanMembresiaRepository planRepository;

    public PlanMembresiaController(PlanMembresiaRepository planRepository) {
        this.planRepository = planRepository;
    }

    @GetMapping
    @Operation(summary = "List all membership plans", description = "Retrieves all available membership plans")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plans retrieved successfully"),
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Plans not found")
    })
    public List<PlanMembresiaResponse> listar() {
        return planRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get membership plan by ID", description = "Retrieves a membership plan by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Membership plan found"),
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Membership plan not found")
    })
    public PlanMembresiaResponse obtenerPorId(
            @Parameter(description = "Membership plan ID", example = "1") @PathVariable Long id) {
        PlanMembresia plan = planRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership plan not found"));
        return toResponse(plan);
    }

    @PostMapping
    @Operation(summary = "Create membership plan", description = "Creates a new membership plan")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Membership plan payload",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            name = "CreatePlanExample",
                            value = """
                                    {
                                      "nombre": "Monthly Access",
                                      "descripcion": "Full access to gym equipment and weights",
                                      "duracionDias": 30,
                                      "precio": 550.00
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "201", description = "Membership plan created successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Resource not found")
    })
    public ResponseEntity<PlanMembresiaResponse> crear(@Valid @RequestBody PlanMembresiaRequest request) {
        PlanMembresia plan = new PlanMembresia();
        plan.setNombre(request.nombre());
        plan.setDescripcion(request.descripcion());
        plan.setDuracionDias(request.duracionDias());
        plan.setPrecio(request.precio());

        PlanMembresia guardado = planRepository.save(plan);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update membership plan", description = "Updates an existing membership plan by ID")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Updated membership plan payload",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            name = "UpdatePlanExample",
                            value = """
                                    {
                                      "nombre": "Quarterly Access",
                                      "descripcion": "90-day full gym access",
                                      "duracionDias": 90,
                                      "precio": 1450.00
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Membership plan updated successfully"),
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Membership plan not found")
    })
    public PlanMembresiaResponse actualizar(
            @Parameter(description = "Membership plan ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody PlanMembresiaRequest request) {
        PlanMembresia plan = planRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership plan not found"));

        plan.setNombre(request.nombre());
        plan.setDescripcion(request.descripcion());
        plan.setDuracionDias(request.duracionDias());
        plan.setPrecio(request.precio());

        return toResponse(planRepository.save(plan));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete membership plan", description = "Deletes a membership plan by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Membership plan not found")
    })
    public void eliminar(@Parameter(description = "Membership plan ID", example = "1") @PathVariable Long id) {
        if (!planRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership plan not found");
        }
        planRepository.deleteById(id);
    }

    private PlanMembresiaResponse toResponse(PlanMembresia p) {
        return new PlanMembresiaResponse(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getDuracionDias(),
                p.getPrecio()
        );
    }
}