package com.btgpactual.fondos.dto;

import com.btgpactual.fondos.model.TipoTransaccion;

import java.time.Instant;

public class TransaccionResponse {

    private String id;
    private TipoTransaccion tipo;
    private String fondoNombre;
    private Long monto;
    private Instant fechaHora;

    public TransaccionResponse() {
    }

    public TransaccionResponse(String id, TipoTransaccion tipo, String fondoNombre, Long monto, Instant fechaHora) {
        this.id = id;
        this.tipo = tipo;
        this.fondoNombre = fondoNombre;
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

    public String getFondoNombre() {
        return fondoNombre;
    }

    public void setFondoNombre(String fondoNombre) {
        this.fondoNombre = fondoNombre;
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

    public static TransaccionResponseBuilder builder() {
        return new TransaccionResponseBuilder();
    }

    public static final class TransaccionResponseBuilder {
        private String id;
        private TipoTransaccion tipo;
        private String fondoNombre;
        private Long monto;
        private Instant fechaHora;

        private TransaccionResponseBuilder() {
        }

        public TransaccionResponseBuilder id(String id) {
            this.id = id;
            return this;
        }

        public TransaccionResponseBuilder tipo(TipoTransaccion tipo) {
            this.tipo = tipo;
            return this;
        }

        public TransaccionResponseBuilder fondoNombre(String fondoNombre) {
            this.fondoNombre = fondoNombre;
            return this;
        }

        public TransaccionResponseBuilder monto(Long monto) {
            this.monto = monto;
            return this;
        }

        public TransaccionResponseBuilder fechaHora(Instant fechaHora) {
            this.fechaHora = fechaHora;
            return this;
        }

        public TransaccionResponse build() {
            return new TransaccionResponse(id, tipo, fondoNombre, monto, fechaHora);
        }
    }
}
