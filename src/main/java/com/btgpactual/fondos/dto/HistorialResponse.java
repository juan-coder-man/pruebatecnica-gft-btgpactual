package com.btgpactual.fondos.dto;

import java.util.List;

public class HistorialResponse {

    private Long clienteId;
    private List<TransaccionResponse> transacciones;

    public HistorialResponse() {
    }

    public HistorialResponse(Long clienteId, List<TransaccionResponse> transacciones) {
        this.clienteId = clienteId;
        this.transacciones = transacciones;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public List<TransaccionResponse> getTransacciones() {
        return transacciones;
    }

    public void setTransacciones(List<TransaccionResponse> transacciones) {
        this.transacciones = transacciones;
    }

    public static HistorialResponseBuilder builder() {
        return new HistorialResponseBuilder();
    }

    public static final class HistorialResponseBuilder {
        private Long clienteId;
        private List<TransaccionResponse> transacciones;

        private HistorialResponseBuilder() {
        }

        public HistorialResponseBuilder clienteId(Long clienteId) {
            this.clienteId = clienteId;
            return this;
        }

        public HistorialResponseBuilder transacciones(List<TransaccionResponse> transacciones) {
            this.transacciones = transacciones;
            return this;
        }

        public HistorialResponse build() {
            return new HistorialResponse(clienteId, transacciones);
        }
    }
}
