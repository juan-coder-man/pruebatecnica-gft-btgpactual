package com.btgpactual.fondos.service;

import com.btgpactual.fondos.dto.SuscripcionRequest;
import com.btgpactual.fondos.dto.TransaccionResponse;
import com.btgpactual.fondos.exception.RecursoNoEncontradoException;
import com.btgpactual.fondos.exception.SaldoInsuficienteException;
import com.btgpactual.fondos.model.Cliente;
import com.btgpactual.fondos.model.Fondo;
import com.btgpactual.fondos.model.PreferenciaNotificacion;
import com.btgpactual.fondos.model.Transaccion;
import com.btgpactual.fondos.repository.ClienteRepository;
import com.btgpactual.fondos.repository.FondoRepository;
import com.btgpactual.fondos.repository.TransaccionRepository;
import com.btgpactual.fondos.service.impl.SuscripcionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuscripcionServiceImplTest {

    @Mock
    private FondoRepository fondoRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private TransaccionRepository transaccionRepository;
    @Mock
    private NotificacionService notificacionService;

    private SuscripcionService suscripcionService;

    private static final Fondo FONDO = Fondo.builder()
            .id(1L)
            .nombre("FPV_TEST")
            .montoMinimoVinculacion(75000L)
            .categoria("FPV")
            .build();

    private static final Cliente CLIENTE = Cliente.builder()
            .id(1L)
            .nombre("Cliente")
            .saldo(500000L)
            .preferenciaNotificacion(PreferenciaNotificacion.EMAIL)
            .email("c@c.com")
            .telefono("+57300")
            .build();

    @BeforeEach
    void setUp() {
        suscripcionService = new SuscripcionServiceImpl(
                fondoRepository, clienteRepository, transaccionRepository, notificacionService);
    }

    @Test
    void suscribir_lanzaRecursoNoEncontradoSiFondoNoExiste() {
        when(fondoRepository.findById(99L)).thenReturn(Optional.empty());
        SuscripcionRequest request = SuscripcionRequest.builder().clienteId(1L).fondoId(99L).build();

        assertThatThrownBy(() -> suscripcionService.suscribir(request))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Fondo no encontrado");
    }

    @Test
    void suscribir_lanzaRecursoNoEncontradoSiClienteNoExiste() {
        when(fondoRepository.findById(1L)).thenReturn(Optional.of(FONDO));
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());
        SuscripcionRequest request = SuscripcionRequest.builder().clienteId(1L).fondoId(1L).build();

        assertThatThrownBy(() -> suscripcionService.suscribir(request))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Cliente no encontrado");
    }

    @Test
    void suscribir_lanzaSaldoInsuficienteSiSaldoMenorAlMinimo() {
        when(fondoRepository.findById(1L)).thenReturn(Optional.of(FONDO));
        Cliente pobre = Cliente.builder().id(1L).nombre("P").saldo(10000L)
                .preferenciaNotificacion(PreferenciaNotificacion.EMAIL).email("e@e.com").telefono("+57").build();
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(pobre));
        SuscripcionRequest request = SuscripcionRequest.builder().clienteId(1L).fondoId(1L).build();

        assertThatThrownBy(() -> suscripcionService.suscribir(request))
                .isInstanceOf(SaldoInsuficienteException.class)
                .hasMessageContaining("No tiene saldo disponible para vincularse al fondo FPV_TEST");
    }

    @Test
    void suscribir_actualizaSaldoYGuardaTransaccion() {
        when(fondoRepository.findById(1L)).thenReturn(Optional.of(FONDO));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(CLIENTE));
        Cliente actualizado = Cliente.builder().id(1L).nombre(CLIENTE.getNombre()).saldo(425000L)
                .preferenciaNotificacion(CLIENTE.getPreferenciaNotificacion()).email(CLIENTE.getEmail()).telefono(CLIENTE.getTelefono()).build();
        when(clienteRepository.updateSaldo(eq(1L), eq(425000L))).thenReturn(actualizado);
        when(transaccionRepository.save(any(Transaccion.class))).thenAnswer(inv -> inv.getArgument(0));

        SuscripcionRequest request = SuscripcionRequest.builder().clienteId(1L).fondoId(1L).build();
        TransaccionResponse response = suscripcionService.suscribir(request);

        assertThat(response.getTipo()).isEqualTo(com.btgpactual.fondos.model.TipoTransaccion.APERTURA);
        assertThat(response.getFondoNombre()).isEqualTo("FPV_TEST");
        assertThat(response.getMonto()).isEqualTo(75000L);
        assertThat(response.getId()).isNotNull();
        verify(clienteRepository).updateSaldo(1L, 425000L);
        verify(transaccionRepository).save(any(Transaccion.class));
        verify(notificacionService).enviarNotificacionSuscripcion(any(), any(), eq("FPV_TEST"), eq(75000L));
    }

    @Test
    void cancelar_devuelveMontoAlClienteYRegistraTransaccionCancelacion() {
        Transaccion apertura = Transaccion.builder()
                .id("tx-1")
                .tipo(com.btgpactual.fondos.model.TipoTransaccion.APERTURA)
                .clienteId(1L)
                .fondoId(1L)
                .monto(75000L)
                .fechaHora(java.time.Instant.now())
                .build();
        when(transaccionRepository.findById("tx-1")).thenReturn(Optional.of(apertura));
        when(fondoRepository.findById(1L)).thenReturn(Optional.of(FONDO));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(CLIENTE));
        Cliente conSaldoActual = Cliente.builder().id(1L).nombre(CLIENTE.getNombre()).saldo(575000L)
                .preferenciaNotificacion(CLIENTE.getPreferenciaNotificacion()).email(CLIENTE.getEmail()).telefono(CLIENTE.getTelefono()).build();
        when(clienteRepository.updateSaldo(eq(1L), eq(575000L))).thenReturn(conSaldoActual);
        when(transaccionRepository.save(any(Transaccion.class))).thenAnswer(inv -> inv.getArgument(0));

        TransaccionResponse response = suscripcionService.cancelar(1L, "tx-1");

        assertThat(response.getTipo()).isEqualTo(com.btgpactual.fondos.model.TipoTransaccion.CANCELACION);
        assertThat(response.getMonto()).isEqualTo(75000L);
        verify(clienteRepository).updateSaldo(1L, 575000L);
        verify(transaccionRepository).save(any(Transaccion.class));
    }

    @Test
    void obtenerHistorial_retornaTransaccionesDelCliente() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(CLIENTE));
        Transaccion t = Transaccion.builder().id("tx-1").tipo(com.btgpactual.fondos.model.TipoTransaccion.APERTURA)
                .clienteId(1L).fondoId(1L).monto(75000L).fechaHora(java.time.Instant.now()).build();
        when(transaccionRepository.findByClienteId(1L)).thenReturn(List.of(t));
        when(fondoRepository.findById(1L)).thenReturn(Optional.of(FONDO));

        var response = suscripcionService.obtenerHistorial(1L);

        assertThat(response.getClienteId()).isEqualTo(1L);
        assertThat(response.getTransacciones()).hasSize(1);
        assertThat(response.getTransacciones().get(0).getFondoNombre()).isEqualTo("FPV_TEST");
    }

    @Test
    void obtenerHistorial_lanzaSiClienteNoExiste() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> suscripcionService.obtenerHistorial(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Cliente no encontrado");
    }
}
