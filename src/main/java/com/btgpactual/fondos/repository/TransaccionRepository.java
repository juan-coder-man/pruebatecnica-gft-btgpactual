package com.btgpactual.fondos.repository;

import com.btgpactual.fondos.model.Transaccion;

import java.util.List;
import java.util.Optional;

public interface TransaccionRepository {

    Transaccion save(Transaccion transaccion);

    List<Transaccion> findByClienteId(Long clienteId);

    Optional<Transaccion> findById(String id);
}
