package com.btgpactual.fondos.model;

import java.util.Objects;

public class Fondo {

    private Long id;
    private String nombre;
    private Long montoMinimoVinculacion;
    private String categoria;

    public Fondo() {
    }

    public Fondo(Long id, String nombre, Long montoMinimoVinculacion, String categoria) {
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

    public static FondoBuilder builder() {
        return new FondoBuilder();
    }

    public static final class FondoBuilder {
        private Long id;
        private String nombre;
        private Long montoMinimoVinculacion;
        private String categoria;

        private FondoBuilder() {
        }

        public FondoBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public FondoBuilder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public FondoBuilder montoMinimoVinculacion(Long montoMinimoVinculacion) {
            this.montoMinimoVinculacion = montoMinimoVinculacion;
            return this;
        }

        public FondoBuilder categoria(String categoria) {
            this.categoria = categoria;
            return this;
        }

        public Fondo build() {
            return new Fondo(id, nombre, montoMinimoVinculacion, categoria);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Fondo fondo = (Fondo) o;
        return Objects.equals(id, fondo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
