package com.electromechanics.backend.informe;

import com.electromechanics.backend.informe.InformeDto.InformeRequest;
import com.electromechanics.backend.informe.InformeDto.InformeResponse;
import com.electromechanics.backend.informe.InformeDto.RevisionRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/informes")
public class InformeController {

    private final InformeService service;

    public InformeController(InformeService service) {
        this.service = service;
    }

    @GetMapping
    public List<InformeResponse> listar(@RequestParam(required = false) Long ordenId,
                                        @RequestParam(required = false) Long tecnicoId) {
        return service.listar(ordenId, tecnicoId);
    }

    @GetMapping("/{id}")
    public InformeResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<InformeResponse> crear(@Valid @RequestBody InformeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}/revision")
    public InformeResponse revisar(@PathVariable Long id, @Valid @RequestBody RevisionRequest request) {
        return service.revisar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
