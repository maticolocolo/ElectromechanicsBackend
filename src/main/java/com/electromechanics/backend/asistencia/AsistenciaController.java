package com.electromechanics.backend.asistencia;

import com.electromechanics.backend.asistencia.AsistenciaDto.MarcacionRequest;
import com.electromechanics.backend.asistencia.AsistenciaDto.MarcacionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/asistencias")
public class AsistenciaController {

    private final AsistenciaService service;

    public AsistenciaController(AsistenciaService service) {
        this.service = service;
    }

    @GetMapping
    public List<MarcacionResponse> listar(@RequestParam(required = false) Long tecnicoId) {
        return service.listar(tecnicoId);
    }

    @PostMapping
    public ResponseEntity<MarcacionResponse> registrar(@Valid @RequestBody MarcacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(request));
    }
}
