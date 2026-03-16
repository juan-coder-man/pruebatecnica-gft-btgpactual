package com.btgpactual.fondos.exception;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

public class ErrorResponse {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;
    private String mensaje;
    private String codigo;

    public ErrorResponse() {
    }

    public ErrorResponse(Instant timestamp, String mensaje, String codigo) {
        this.timestamp = timestamp;
        this.mensaje = mensaje;
        this.codigo = codigo;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public static ErrorResponseBuilder builder() {
        return new ErrorResponseBuilder();
    }

    public static final class ErrorResponseBuilder {
        private Instant timestamp;
        private String mensaje;
        private String codigo;

        private ErrorResponseBuilder() {
        }

        public ErrorResponseBuilder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public ErrorResponseBuilder mensaje(String mensaje) {
            this.mensaje = mensaje;
            return this;
        }

        public ErrorResponseBuilder codigo(String codigo) {
            this.codigo = codigo;
            return this;
        }

        public ErrorResponse build() {
            return new ErrorResponse(timestamp, mensaje, codigo);
        }
    }
}
