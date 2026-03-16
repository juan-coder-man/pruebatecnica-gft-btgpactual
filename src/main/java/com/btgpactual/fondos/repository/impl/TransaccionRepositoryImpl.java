package com.btgpactual.fondos.repository.impl;

import com.btgpactual.fondos.model.Transaccion;
import com.btgpactual.fondos.repository.TransaccionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;

@Repository
public class TransaccionRepositoryImpl implements TransaccionRepository {

    private static final Logger log = LoggerFactory.getLogger(TransaccionRepositoryImpl.class);
    private static final String CLASSPATH_FILE = "data/transacciones.json";
    private static final String DATA_FILE_NAME = "transacciones.json";

    private final ObjectMapper objectMapper;
    private final String dataPath;
    private final List<Transaccion> transacciones = new CopyOnWriteArrayList<>();
    private final ReentrantLock writeLock = new ReentrantLock();

    public TransaccionRepositoryImpl(
            ObjectMapper objectMapper,
            @Value("${app.data.path:./data}") String dataPath) {
        this.objectMapper = objectMapper.copy()
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.dataPath = dataPath;
    }

    @PostConstruct
    public void load() {
        Path file = Paths.get(dataPath, DATA_FILE_NAME);
        try {
            if (Files.exists(file)) {
                try (InputStream is = Files.newInputStream(file)) {
                    loadFromStream(is);
                }
                log.debug("Cargadas {} transacciones desde {}", transacciones.size(), file);
            } else {
                try (InputStream is = new ClassPathResource(CLASSPATH_FILE).getInputStream()) {
                    loadFromStream(is);
                }
                log.debug("Cargadas {} transacciones desde classpath", transacciones.size());
            }
        } catch (IOException e) {
            log.error("Error cargando transacciones", e);
            transacciones.clear();
        }
    }

    private void loadFromStream(InputStream is) throws IOException {
        List<Transaccion> loaded = objectMapper.readValue(is, new TypeReference<>() {});
        transacciones.clear();
        transacciones.addAll(loaded);
    }

    private void persist() {
        Path dir = Paths.get(dataPath);
        try {
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            Path file = dir.resolve(DATA_FILE_NAME);
            writeLock.lock();
            try {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), new ArrayList<>(transacciones));
            } finally {
                writeLock.unlock();
            }
        } catch (IOException e) {
            log.error("Error persistiendo transacciones", e);
        }
    }

    @Override
    public Transaccion save(Transaccion transaccion) {
        transacciones.add(transaccion);
        persist();
        return transaccion;
    }

    @Override
    public List<Transaccion> findByClienteId(Long clienteId) {
        return transacciones.stream()
                .filter(t -> t.getClienteId().equals(clienteId))
                .sorted((a, b) -> b.getFechaHora().compareTo(a.getFechaHora()))
                .toList();
    }

    @Override
    public Optional<Transaccion> findById(String id) {
        return transacciones.stream().filter(t -> t.getId().equals(id)).findFirst();
    }
}
