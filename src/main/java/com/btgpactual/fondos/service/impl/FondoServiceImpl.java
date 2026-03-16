package com.btgpactual.fondos.service.impl;

import com.btgpactual.fondos.model.Fondo;
import com.btgpactual.fondos.repository.FondoRepository;
import com.btgpactual.fondos.service.FondoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FondoServiceImpl implements FondoService {

    private static final Logger log = LoggerFactory.getLogger(FondoServiceImpl.class);

    private final FondoRepository fondoRepository;

    public FondoServiceImpl(FondoRepository fondoRepository) {
        this.fondoRepository = fondoRepository;
    }

    @Override
    public List<Fondo> listarFondos() {
        log.debug("Listando fondos");
        return fondoRepository.findAll();
    }

    @Override
    public Optional<Fondo> obtenerPorId(Long id) {
        log.debug("Obteniendo fondo por id: {}", id);
        return fondoRepository.findById(id);
    }
}
