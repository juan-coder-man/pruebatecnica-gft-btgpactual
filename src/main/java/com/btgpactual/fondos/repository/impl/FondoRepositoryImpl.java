package com.btgpactual.fondos.repository.impl;

import com.btgpactual.fondos.model.Fondo;
import com.btgpactual.fondos.repository.FondoRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class FondoRepositoryImpl implements FondoRepository {

    private static final Logger log = LoggerFactory.getLogger(FondoRepositoryImpl.class);
    private static final String DATA_FILE = "data/fondos.json";

    private final ObjectMapper objectMapper;
    private final List<Fondo> fondos = new CopyOnWriteArrayList<>();

    public FondoRepositoryImpl(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void load() {
        try (InputStream is = new ClassPathResource(DATA_FILE).getInputStream()) {
            List<Fondo> loaded = objectMapper.readValue(is, new TypeReference<>() {});
            fondos.clear();
            fondos.addAll(loaded);
            log.debug("Cargados {} fondos desde {}", fondos.size(), DATA_FILE);
        } catch (IOException e) {
            log.error("Error cargando fondos desde {}", DATA_FILE, e);
            throw new IllegalStateException("No se pudo cargar el catálogo de fondos", e);
        }
    }

    @Override
    public List<Fondo> findAll() {
        return List.copyOf(fondos);
    }

    @Override
    public Optional<Fondo> findById(Long id) {
        return fondos.stream().filter(f -> f.getId().equals(id)).findFirst();
    }
}
