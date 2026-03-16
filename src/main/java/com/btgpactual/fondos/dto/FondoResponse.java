package com.btgpactual.fondos.dto;

public class FondoResponse {

    private Long id;
    private String nombre;
    private Long montoMinimoVinculacion;
    private String categoria;

    public FondoResponse() {
    }

    public FondoResponse(Long id, String nombre, Long montoMinimoVinculacion, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.montoMinimoVinculacion = montoMinimoVinculacion;
        this.categoria = categoria;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getMontoMinimoVinculacion() {
        return montoMinimoVinculacion;
    }

    public void setMontoMinimoVinculacion(Long montoMinimoVinculacion) {
        this.montoMinimoVinculacion = montoMinimoVinculacion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public static FondoResponseBuilder builder() {
        return new FondoResponseBuilder();
    }

    public static final class FondoResponseBuilder {
        private Long id;
        private String nombre;
        private Long montoMinimoVinculacion;
        private String categoria;

        private FondoResponseBuilder() {
        }

        public FondoResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public FondoResponseBuilder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public FondoResponseBuilder montoMinimoVinculacion(Long montoMinimoVinculacion) {
            this.montoMinimoVinculacion = montoMinimoVinculacion;
            return this;
        }

        public FondoResponseBuilder categoria(String categoria) {
            this.categoria = categoria;
            return this;
        }

        public FondoResponse build() {
            return new FondoResponse(id, nombre, montoMinimoVinculacion, categoria);
        }
    }
}
