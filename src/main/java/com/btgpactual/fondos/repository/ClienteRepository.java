package com.btgpactual.fondos.repository;

import com.btgpactual.fondos.model.Cliente;

import java.util.Optional;

public interface ClienteRepository {

    Optional<Cliente> findById(Long id);

    Cliente updateSaldo(Long clienteId, Long nuevoSaldo);
}
