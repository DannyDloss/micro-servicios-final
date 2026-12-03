package com.universidad.auth.controller;

import com.universidad.auth.dto.LoginRequest;
import com.universidad.auth.dto.LoginResponse;
import com.universidad.auth.dto.UsuarioCreadoResponse;
import com.universidad.auth.dto.UsuarioRequest;
import com.universidad.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión y emisión de JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve un JWT con el rol y el identificador de estudiante")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest solicitud) {
        return ResponseEntity.ok(authService.login(solicitud.username(), solicitud.password()));
    }

    @PostMapping("/usuarios")
    @Operation(summary = "Crear acceso de estudiante", description = "Solo ADMIN; crea el usuario de acceso asociado a una ficha académica")
    public ResponseEntity<UsuarioCreadoResponse> crearPerfilEstudiante(
            @Valid @RequestBody UsuarioRequest solicitud,
            @RequestHeader(value = "X-Rol", defaultValue = "") String rol) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.crearPerfilEstudiante(solicitud, rol));
    }
}
