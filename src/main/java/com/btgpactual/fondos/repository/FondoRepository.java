package com.btgpactual.fondos.repository;

import com.btgpactual.fondos.model.Fondo;

import java.util.List;
import java.util.Optional;

public interface FondoRepository {

    List<Fondo> findAll();

    Optional<Fondo> findById(Long id);
}
