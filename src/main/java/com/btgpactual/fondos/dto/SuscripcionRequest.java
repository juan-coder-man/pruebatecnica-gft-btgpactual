package com.btgpactual.fondos.dto;

import com.btgpactual.fondos.model.PreferenciaNotificacion;
import jakarta.validation.constraints.NotNull;

public class SuscripcionRequest {

    @NotNull(message = "clienteId es requerido")
    private Long clienteId;

    @NotNull(message = "fondoId es requerido")
    private Long fondoId;

    private PreferenciaNotificacion preferenciaNotificacion;

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Long getFondoId() {
        return fondoId;
    }

    public void setFondoId(Long fondoId) {
        this.fondoId = fondoId;
    }

    public PreferenciaNotificacion getPreferenciaNotificacion() {
        return preferenciaNotificacion;
    }

    public void setPreferenciaNotificacion(PreferenciaNotificacion preferenciaNotificacion) {
        this.preferenciaNotificacion = preferenciaNotificacion;
    }

    public static SuscripcionRequestBuilder builder() {
        return new SuscripcionRequestBuilder();
    }

    public static final class SuscripcionRequestBuilder {
        private Long clienteId;
        private Long fondoId;
        private PreferenciaNotificacion preferenciaNotificacion;

        private SuscripcionRequestBuilder() {
        }

        public SuscripcionRequestBuilder clienteId(Long clienteId) {
            this.clienteId = clienteId;
            return this;
        }

        public SuscripcionRequestBuilder fondoId(Long fondoId) {
            this.fondoId = fondoId;
            return this;
        }

        public SuscripcionRequestBuilder preferenciaNotificacion(PreferenciaNotificacion preferenciaNotificacion) {
            this.preferenciaNotificacion = preferenciaNotificacion;
            return this;
        }

        public SuscripcionRequest build() {
            SuscripcionRequest r = new SuscripcionRequest();
            r.setClienteId(clienteId);
            r.setFondoId(fondoId);
            r.setPreferenciaNotificacion(preferenciaNotificacion);
            return r;
        }
    }
}
