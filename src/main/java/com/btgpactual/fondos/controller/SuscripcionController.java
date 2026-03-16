package com.btgpactual.fondos.controller;

import com.btgpactual.fondos.dto.CancelacionRequest;
import com.btgpactual.fondos.dto.HistorialResponse;
import com.btgpactual.fondos.dto.SuscripcionRequest;
import com.btgpactual.fondos.dto.TransaccionResponse;
import com.btgpactual.fondos.exception.ErrorResponse;
import com.btgpactual.fondos.service.SuscripcionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Suscripciones", description = "Suscripción, cancelación e historial de transacciones")
public class SuscripcionController {

    private final SuscripcionService suscripcionService;

    public SuscripcionController(SuscripcionService suscripcionService) {
        this.suscripcionService = suscripcionService;
    }

    @PostMapping("/suscripciones")
    @Operation(summary = "Suscribirse a un fondo", description = "Apertura de suscripción al fondo indicado. Descuenta el monto mínimo del saldo del cliente y envía notificación según preferencia.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Suscripción creada"),
            @ApiResponse(responseCode = "400", description = "Saldo insuficiente o validación fallida",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cliente o fondo no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<TransaccionResponse> suscribir(@Valid @RequestBody SuscripcionRequest request) {
        TransaccionResponse response = suscripcionService.suscribir(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/suscripciones/cancelar")
    @Operation(summary = "Cancelar suscripción", description = "Cancela una suscripción previa (transacción de apertura). El monto se devuelve al saldo del cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cancelación registrada"),
            @ApiResponse(responseCode = "400", description = "Transacción ya cancelada o inválida",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cliente o transacción no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<TransaccionResponse> cancelar(@Valid @RequestBody CancelacionRequest request) {
        TransaccionResponse response = suscripcionService.cancelar(request.getClienteId(), request.getTransaccionId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/clientes/{clienteId}/transacciones")
    @Operation(summary = "Historial de transacciones", description = "Obtiene el historial de aperturas y cancelaciones del cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial del cliente"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<HistorialResponse> historial(@PathVariable Long clienteId) {
        HistorialResponse response = suscripcionService.obtenerHistorial(clienteId);
        return ResponseEntity.ok(response);
    }
}
