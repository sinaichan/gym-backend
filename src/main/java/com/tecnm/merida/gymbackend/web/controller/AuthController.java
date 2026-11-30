package com.tecnm.merida.gymbackend.web.controller;

import com.tecnm.merida.gymbackend.persistence.entity.Miembro;
import com.tecnm.merida.gymbackend.persistence.repository.MiembroRepository;
import com.tecnm.merida.gymbackend.security.JwtService;
import com.tecnm.merida.gymbackend.web.dto.AuthResponse;
import com.tecnm.merida.gymbackend.web.dto.LoginRequest;
import com.tecnm.merida.gymbackend.web.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final MiembroRepository miembroRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(
            MiembroRepository miembroRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.miembroRepository = miembroRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        if (miembroRepository.findByCorreo(request.correo()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already registered");
        }

        Miembro miembro = new Miembro();
        miembro.setNombre(request.nombre());
        miembro.setCorreo(request.correo());
        miembro.setPassword(passwordEncoder.encode(request.password()));
        miembro.setFechaRegistro(LocalDate.now());
        miembro.setActivo(true);

        Miembro guardado = miembroRepository.save(miembro);
        String token = jwtService.generateToken(guardado.getCorreo());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, guardado.getId(), guardado.getNombre(), guardado.getCorreo()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.correo(), request.password())
        );

        Miembro miembro = miembroRepository.findByCorreo(request.correo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String token = jwtService.generateToken(miembro.getCorreo());
        return ResponseEntity.ok(
                new AuthResponse(token, miembro.getId(), miembro.getNombre(), miembro.getCorreo())
        );
    }
}