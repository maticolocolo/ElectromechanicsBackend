package com.electromechanics.backend.usuario;

import com.electromechanics.backend.usuario.UsuarioDto.LoginRequest;
import com.electromechanics.backend.usuario.UsuarioDto.MensajeResponse;
import com.electromechanics.backend.usuario.UsuarioDto.RecuperarRequest;
import com.electromechanics.backend.usuario.UsuarioDto.RegistroRequest;
import com.electromechanics.backend.usuario.UsuarioDto.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Inicio de sesion, registro y recuperacion de contrasena. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return UsuarioResponse.desde(service.login(request));
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario nuevo = service.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.desde(nuevo));
    }

    @PostMapping("/recuperar")
    public MensajeResponse recuperar(@Valid @RequestBody RecuperarRequest request) {
        service.recuperarPassword(request);
        return new MensajeResponse("Contraseña actualizada. Ya puedes iniciar sesión.");
    }
}
