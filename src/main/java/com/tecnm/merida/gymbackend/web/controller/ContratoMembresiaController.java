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
    public List<ContratoMembresiaResponse> listar() {
        return contratoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ContratoMembresiaResponse obtenerPorId(@PathVariable Long id) {
        ContratoMembresia contrato = contratoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership contract not found"));
        return toResponse(contrato);
    }

    @PostMapping
    @Transactional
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
    public void eliminar(@PathVariable Long id) {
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