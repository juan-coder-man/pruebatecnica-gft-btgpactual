package com.btgpactual.fondos.controller;

import com.btgpactual.fondos.dto.FondoResponse;
import com.btgpactual.fondos.exception.RecursoNoEncontradoException;
import com.btgpactual.fondos.model.Fondo;
import com.btgpactual.fondos.service.FondoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fondos")
@Tag(name = "Fondos", description = "Catálogo de fondos de inversión")
public class FondoController {

    private final FondoService fondoService;

    public FondoController(FondoService fondoService) {
        this.fondoService = fondoService;
    }

    @GetMapping
    @Operation(summary = "Listar fondos", description = "Obtiene el catálogo de fondos disponibles")
    @ApiResponse(responseCode = "200", description = "Lista de fondos")
    public ResponseEntity<List<FondoResponse>> listar() {
        List<FondoResponse> body = fondoService.listarFondos().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(body);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener fondo por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fondo encontrado"),
            @ApiResponse(responseCode = "404", description = "Fondo no encontrado",
                    content = @Content(schema = @Schema(implementation = com.btgpactual.fondos.exception.ErrorResponse.class)))
    })
    public ResponseEntity<FondoResponse> obtenerPorId(@PathVariable Long id) {
        Fondo fondo = fondoService.obtenerPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Fondo no encontrado: " + id));
        return ResponseEntity.ok(toResponse(fondo));
    }

    private FondoResponse toResponse(Fondo f) {
        return FondoResponse.builder()
                .id(f.getId())
                .nombre(f.getNombre())
                .montoMinimoVinculacion(f.getMontoMinimoVinculacion())
                .categoria(f.getCategoria())
                .build();
    }
}
