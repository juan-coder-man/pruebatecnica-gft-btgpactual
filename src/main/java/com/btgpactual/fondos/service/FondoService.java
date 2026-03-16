package com.btgpactual.fondos.service;

import com.btgpactual.fondos.model.Fondo;

import java.util.List;
import java.util.Optional;

public interface FondoService {

    List<Fondo> listarFondos();

    Optional<Fondo> obtenerPorId(Long id);
}
