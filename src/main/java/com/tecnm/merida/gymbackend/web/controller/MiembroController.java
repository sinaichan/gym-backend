package com.tecnm.merida.gymbackend.web.controller;

import com.tecnm.merida.gymbackend.persistence.entity.Miembro;
import com.tecnm.merida.gymbackend.persistence.repository.MiembroRepository;
import com.tecnm.merida.gymbackend.web.dto.MiembroCreateRequest;
import com.tecnm.merida.gymbackend.web.dto.MiembroResponse;
import com.tecnm.merida.gymbackend.web.dto.MiembroUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/miembros")
public class MiembroController {

    private final MiembroRepository miembroRepository;
    private final PasswordEncoder passwordEncoder;

    public MiembroController(MiembroRepository miembroRepository, PasswordEncoder passwordEncoder) {
        this.miembroRepository = miembroRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<MiembroResponse> listar() {
        return miembroRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public MiembroResponse obtenerPorId(@PathVariable Long id) {
        Miembro miembro = miembroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));
        return toResponse(miembro);
    }

    @PostMapping
    public ResponseEntity<MiembroResponse> crear(@Valid @RequestBody MiembroCreateRequest request) {
        if (miembroRepository.findByCorreo(request.correo()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already registered");
        }

        Miembro miembro = new Miembro();
        miembro.setNombre(request.nombre());
        miembro.setCorreo(request.correo());
        miembro.setPassword(passwordEncoder.encode(request.password()));
        miembro.setFechaRegistro(LocalDate.now());
        miembro.setActivo(request.activo() != null ? request.activo() : true);

        Miembro guardado = miembroRepository.save(miembro);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardado));
    }

    @PutMapping("/{id}")
    public MiembroResponse actualizar(@PathVariable Long id, @Valid @RequestBody MiembroUpdateRequest request) {
        Miembro miembro = miembroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));

        miembro.setNombre(request.nombre());
        miembro.setCorreo(request.correo());
        miembro.setActivo(request.activo());

        return toResponse(miembroRepository.save(miembro));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        if (!miembroRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found");
        }
        miembroRepository.deleteById(id);
    }

    private MiembroResponse toResponse(Miembro m) {
        return new MiembroResponse(
                m.getId(),
                m.getNombre(),
                m.getCorreo(),
                m.getFechaRegistro(),
                m.getActivo()
        );
    }
}