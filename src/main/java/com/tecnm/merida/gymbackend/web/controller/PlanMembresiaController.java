package com.tecnm.merida.gymbackend.web.controller;

import com.tecnm.merida.gymbackend.persistence.entity.PlanMembresia;
import com.tecnm.merida.gymbackend.persistence.repository.PlanMembresiaRepository;
import com.tecnm.merida.gymbackend.web.dto.PlanMembresiaRequest;
import com.tecnm.merida.gymbackend.web.dto.PlanMembresiaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/planes")
public class PlanMembresiaController {

    private final PlanMembresiaRepository planRepository;

    public PlanMembresiaController(PlanMembresiaRepository planRepository) {
        this.planRepository = planRepository;
    }

    @GetMapping
    public List<PlanMembresiaResponse> listar() {
        return planRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public PlanMembresiaResponse obtenerPorId(@PathVariable Long id) {
        PlanMembresia plan = planRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership plan not found"));
        return toResponse(plan);
    }

    @PostMapping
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
    public PlanMembresiaResponse actualizar(@PathVariable Long id, @Valid @RequestBody PlanMembresiaRequest request) {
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
    public void eliminar(@PathVariable Long id) {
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