package com.btgpactual.fondos.dto;

import jakarta.validation.constraints.NotNull;

public class CancelacionRequest {

    @NotNull(message = "clienteId es requerido")
    private Long clienteId;

    @NotNull(message = "transaccionId es requerido")
    private String transaccionId;

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getTransaccionId() {
        return transaccionId;
    }

    public void setTransaccionId(String transaccionId) {
        this.transaccionId = transaccionId;
    }
}
