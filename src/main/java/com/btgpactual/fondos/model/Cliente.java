package com.btgpactual.fondos.model;

import java.util.Objects;

public class Cliente {

    private Long id;
    private String nombre;
    private Long saldo;
    private PreferenciaNotificacion preferenciaNotificacion;
    private String email;
    private String telefono;

    public Cliente() {
    }

    public Cliente(Long id, String nombre, Long saldo, PreferenciaNotificacion preferenciaNotificacion, String email, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.saldo = saldo;
        this.preferenciaNotificacion = preferenciaNotificacion;
        this.email = email;
        this.telefono = telefono;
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

    public Long getSaldo() {
        return saldo;
    }

    public void setSaldo(Long saldo) {
        this.saldo = saldo;
    }

    public PreferenciaNotificacion getPreferenciaNotificacion() {
        return preferenciaNotificacion;
    }

    public void setPreferenciaNotificacion(PreferenciaNotificacion preferenciaNotificacion) {
        this.preferenciaNotificacion = preferenciaNotificacion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public static ClienteBuilder builder() {
        return new ClienteBuilder();
    }

    public static final class ClienteBuilder {
        private Long id;
        private String nombre;
        private Long saldo;
        private PreferenciaNotificacion preferenciaNotificacion;
        private String email;
        private String telefono;

        private ClienteBuilder() {
        }

        public ClienteBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ClienteBuilder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public ClienteBuilder saldo(Long saldo) {
            this.saldo = saldo;
            return this;
        }

        public ClienteBuilder preferenciaNotificacion(PreferenciaNotificacion preferenciaNotificacion) {
            this.preferenciaNotificacion = preferenciaNotificacion;
            return this;
        }

        public ClienteBuilder email(String email) {
            this.email = email;
            return this;
        }

        public ClienteBuilder telefono(String telefono) {
            this.telefono = telefono;
            return this;
        }

        public Cliente build() {
            return new Cliente(id, nombre, saldo, preferenciaNotificacion, email, telefono);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cliente cliente = (Cliente) o;
        return Objects.equals(id, cliente.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
