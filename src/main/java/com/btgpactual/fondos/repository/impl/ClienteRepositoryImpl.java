package com.btgpactual.fondos.repository.impl;

import com.btgpactual.fondos.model.Cliente;
import com.btgpactual.fondos.repository.ClienteRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Repository
public class ClienteRepositoryImpl implements ClienteRepository {

    private static final Logger log = LoggerFactory.getLogger(ClienteRepositoryImpl.class);
    private static final String CLASSPATH_FILE = "data/clientes.json";
    private static final String DATA_FILE_NAME = "clientes.json";

    private final ObjectMapper objectMapper;
    private final String dataPath;
    private final ConcurrentHashMap<Long, Cliente> clientes = new ConcurrentHashMap<>();
    private final ReentrantLock writeLock = new ReentrantLock();

    public ClienteRepositoryImpl(
            ObjectMapper objectMapper,
            @Value("${app.data.path:./data}") String dataPath) {
        this.objectMapper = objectMapper;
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
                log.debug("Cargados {} clientes desde {}", clientes.size(), file);
            } else {
                try (InputStream is = new ClassPathResource(CLASSPATH_FILE).getInputStream()) {
                    loadFromStream(is);
                }
                log.debug("Cargados {} clientes desde classpath", clientes.size());
            }
        } catch (IOException e) {
            log.error("Error cargando clientes", e);
            throw new IllegalStateException("No se pudo cargar datos de clientes", e);
        }
    }

    private void loadFromStream(InputStream is) throws IOException {
        List<Cliente> loaded = objectMapper.readValue(is, new TypeReference<>() {});
        clientes.clear();
        loaded.forEach(c -> clientes.put(c.getId(), c));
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
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), clientes.values().stream().toList());
            } finally {
                writeLock.unlock();
            }
        } catch (IOException e) {
            log.error("Error persistiendo clientes", e);
        }
    }

    @Override
    public Optional<Cliente> findById(Long id) {
        return Optional.ofNullable(clientes.get(id));
    }

    @Override
    public Cliente updateSaldo(Long clienteId, Long nuevoSaldo) {
        Cliente c = clientes.get(clienteId);
        if (c == null) {
            return null;
        }
        Cliente updated = Cliente.builder()
                .id(c.getId())
                .nombre(c.getNombre())
                .saldo(nuevoSaldo)
                .preferenciaNotificacion(c.getPreferenciaNotificacion())
                .email(c.getEmail())
                .telefono(c.getTelefono())
                .build();
        clientes.put(clienteId, updated);
        persist();
        return updated;
    }
}
