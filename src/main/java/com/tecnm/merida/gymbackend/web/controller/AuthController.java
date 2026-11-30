package com.tecnm.merida.gymbackend.web.controller;

import com.tecnm.merida.gymbackend.persistence.entity.Miembro;
import com.tecnm.merida.gymbackend.persistence.repository.MiembroRepository;
import com.tecnm.merida.gymbackend.security.JwtService;
import com.tecnm.merida.gymbackend.web.dto.AuthResponse;
import com.tecnm.merida.gymbackend.web.dto.LoginRequest;
import com.tecnm.merida.gymbackend.web.dto.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Authentication", description = "Endpoints for member registration and JWT token login")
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
    @Operation(summary = "Register a new member", description = "Creates a member account and returns a JWT bearer token")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Member registration payload",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            name = "RegisterExample",
                            value = """
                                    {
                                      "nombre": "Joana Chan",
                                      "correo": "joana@gym.com",
                                      "password": "secretPassword123"
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Member registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or email already registered"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Resource not found")
    })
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
    @Operation(summary = "Authenticate member", description = "Validates credentials and returns a JWT bearer token")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Login credentials",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            name = "LoginExample",
                            value = """
                                    {
                                      "correo": "joana@gym.com",
                                      "password": "secretPassword123"
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authenticated successfully"),
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials or unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Member not found")
    })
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