package com.btgpactual.fondos.model;

import java.time.Instant;
import java.util.Objects;

public class Transaccion {

    private String id;
    private TipoTransaccion tipo;
    private Long clienteId;
    private Long fondoId;
    private Long monto;
    private Instant fechaHora;

    public Transaccion() {
    }

    public Transaccion(String id, TipoTransaccion tipo, Long clienteId, Long fondoId, Long monto, Instant fechaHora) {
        this.id = id;
        this.tipo = tipo;
        this.clienteId = clienteId;
        this.fondoId = fondoId;
        this.monto = monto;
        this.fechaHora = fechaHora;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public TipoTransaccion getTipo() {
        return tipo;
    }

    public void setTipo(TipoTransaccion tipo) {
        this.tipo = tipo;
    }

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

    public Long getMonto() {
        return monto;
    }

    public void setMonto(Long monto) {
        this.monto = monto;
    }

    public Instant getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Instant fechaHora) {
        this.fechaHora = fechaHora;
    }

    public static TransaccionBuilder builder() {
        return new TransaccionBuilder();
    }

    public static final class TransaccionBuilder {
        private String id;
        private TipoTransaccion tipo;
        private Long clienteId;
        private Long fondoId;
        private Long monto;
        private Instant fechaHora;

        private TransaccionBuilder() {
        }

        public TransaccionBuilder id(String id) {
            this.id = id;
            return this;
        }

        public TransaccionBuilder tipo(TipoTransaccion tipo) {
            this.tipo = tipo;
            return this;
        }

        public TransaccionBuilder clienteId(Long clienteId) {
            this.clienteId = clienteId;
            return this;
        }

        public TransaccionBuilder fondoId(Long fondoId) {
            this.fondoId = fondoId;
            return this;
        }

        public TransaccionBuilder monto(Long monto) {
            this.monto = monto;
            return this;
        }

        public TransaccionBuilder fechaHora(Instant fechaHora) {
            this.fechaHora = fechaHora;
            return this;
        }

        public Transaccion build() {
            return new Transaccion(id, tipo, clienteId, fondoId, monto, fechaHora);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaccion that = (Transaccion) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
