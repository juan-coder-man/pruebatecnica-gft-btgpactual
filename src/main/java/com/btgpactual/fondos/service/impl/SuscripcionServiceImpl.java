package com.btgpactual.fondos.service.impl;

import com.btgpactual.fondos.dto.HistorialResponse;
import com.btgpactual.fondos.dto.SuscripcionRequest;
import com.btgpactual.fondos.dto.TransaccionResponse;
import com.btgpactual.fondos.exception.RecursoNoEncontradoException;
import com.btgpactual.fondos.exception.SaldoInsuficienteException;
import com.btgpactual.fondos.model.Cliente;
import com.btgpactual.fondos.model.Fondo;
import com.btgpactual.fondos.model.PreferenciaNotificacion;
import com.btgpactual.fondos.model.TipoTransaccion;
import com.btgpactual.fondos.model.Transaccion;
import com.btgpactual.fondos.repository.ClienteRepository;
import com.btgpactual.fondos.repository.FondoRepository;
import com.btgpactual.fondos.repository.TransaccionRepository;
import com.btgpactual.fondos.service.NotificacionService;
import com.btgpactual.fondos.service.SuscripcionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class SuscripcionServiceImpl implements SuscripcionService {

    private static final Logger log = LoggerFactory.getLogger(SuscripcionServiceImpl.class);

    private final FondoRepository fondoRepository;
    private final ClienteRepository clienteRepository;
    private final TransaccionRepository transaccionRepository;
    private final NotificacionService notificacionService;

    public SuscripcionServiceImpl(
            FondoRepository fondoRepository,
            ClienteRepository clienteRepository,
            TransaccionRepository transaccionRepository,
            NotificacionService notificacionService) {
        this.fondoRepository = fondoRepository;
        this.clienteRepository = clienteRepository;
        this.transaccionRepository = transaccionRepository;
        this.notificacionService = notificacionService;
    }

    @Override
    public TransaccionResponse suscribir(SuscripcionRequest request) {
        log.info("Solicitud de suscripción: clienteId={}, fondoId={}", request.getClienteId(), request.getFondoId());

        Fondo fondo = fondoRepository.findById(request.getFondoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Fondo no encontrado: " + request.getFondoId()));

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado: " + request.getClienteId()));

        Long montoMinimo = fondo.getMontoMinimoVinculacion();
        if (cliente.getSaldo() < montoMinimo) {
            String mensaje = "No tiene saldo disponible para vincularse al fondo " + fondo.getNombre();
            log.debug("Saldo insuficiente para suscripción: cliente={}, fondo={}, saldo={}, mínimo={}",
                    request.getClienteId(), fondo.getNombre(), cliente.getSaldo(), montoMinimo);
            throw new SaldoInsuficienteException(mensaje);
        }

        Long nuevoSaldo = cliente.getSaldo() - montoMinimo;
        clienteRepository.updateSaldo(cliente.getId(), nuevoSaldo);

        Transaccion transaccion = Transaccion.builder()
                .id(UUID.randomUUID().toString())
                .tipo(TipoTransaccion.APERTURA)
                .clienteId(cliente.getId())
                .fondoId(fondo.getId())
                .monto(montoMinimo)
                .fechaHora(Instant.now())
                .build();
        transaccionRepository.save(transaccion);

        PreferenciaNotificacion preferencia = request.getPreferenciaNotificacion() != null
                ? request.getPreferenciaNotificacion()
                : cliente.getPreferenciaNotificacion();
        String destino = PreferenciaNotificacion.SMS.equals(preferencia) ? cliente.getTelefono() : cliente.getEmail();
        notificacionService.enviarNotificacionSuscripcion(preferencia, destino, fondo.getNombre(), montoMinimo);

        log.info("Suscripción realizada: transaccionId={}, clienteId={}, fondo={}", transaccion.getId(), cliente.getId(), fondo.getNombre());
        return toResponse(transaccion, fondo.getNombre());
    }

    @Override
    public TransaccionResponse cancelar(Long clienteId, String transaccionId) {
        log.info("Solicitud de cancelación: clienteId={}, transaccionId={}", clienteId, transaccionId);

        Transaccion transaccion = transaccionRepository.findById(transaccionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Transacción no encontrada: " + transaccionId));

        if (!transaccion.getClienteId().equals(clienteId)) {
            throw new RecursoNoEncontradoException("La transacción no pertenece al cliente");
        }

        if (TipoTransaccion.CANCELACION.equals(transaccion.getTipo())) {
            throw new IllegalArgumentException("La transacción ya fue cancelada");
        }

        Fondo fondo = fondoRepository.findById(transaccion.getFondoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Fondo no encontrado: " + transaccion.getFondoId()));

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado: " + clienteId));

        Long montoDevolucion = transaccion.getMonto();
        Long nuevoSaldo = cliente.getSaldo() + montoDevolucion;
        clienteRepository.updateSaldo(clienteId, nuevoSaldo);

        Transaccion cancelacion = Transaccion.builder()
                .id(UUID.randomUUID().toString())
                .tipo(TipoTransaccion.CANCELACION)
                .clienteId(clienteId)
                .fondoId(fondo.getId())
                .monto(montoDevolucion)
                .fechaHora(Instant.now())
                .build();
        transaccionRepository.save(cancelacion);

        log.info("Cancelación realizada: transaccionId={}, clienteId={}, fondo={}, monto devuelto={}",
                cancelacion.getId(), clienteId, fondo.getNombre(), montoDevolucion);
        return toResponse(cancelacion, fondo.getNombre());
    }

    @Override
    public HistorialResponse obtenerHistorial(Long clienteId) {
        log.debug("Obteniendo historial para clienteId={}", clienteId);
        if (clienteRepository.findById(clienteId).isEmpty()) {
            throw new RecursoNoEncontradoException("Cliente no encontrado: " + clienteId);
        }
        List<Transaccion> transacciones = transaccionRepository.findByClienteId(clienteId);
        List<TransaccionResponse> responses = transacciones.stream()
                .map(t -> {
                    String nombreFondo = fondoRepository.findById(t.getFondoId())
                            .map(Fondo::getNombre)
                            .orElse("N/A");
                    return toResponse(t, nombreFondo);
                })
                .toList();
        return HistorialResponse.builder()
                .clienteId(clienteId)
                .transacciones(responses)
                .build();
    }

    private TransaccionResponse toResponse(Transaccion t, String fondoNombre) {
        return TransaccionResponse.builder()
                .id(t.getId())
                .tipo(t.getTipo())
                .fondoNombre(fondoNombre)
                .monto(t.getMonto())
                .fechaHora(t.getFechaHora())
                .build();
    }
}
