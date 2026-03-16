package com.btgpactual.fondos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SuscripcionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void suscribir_creaTransaccionYRetorna201() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "clienteId", 1,
                "fondoId", 1
        ));
        mockMvc.perform(post("/api/suscripciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("APERTURA"))
                .andExpect(jsonPath("$.fondoNombre").value("FPV_BTG_PACTUAL_RECAUDADORA"))
                .andExpect(jsonPath("$.monto").value(75000));
    }

    @Test
    void suscribir_saldoInsuficiente_retorna400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "clienteId", 1,
                "fondoId", 4
        ));
        mockMvc.perform(post("/api/suscripciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SALDO_INSUFICIENTE"))
                .andExpect(jsonPath("$.mensaje", containsString("No tiene saldo disponible")));
    }

    @Test
    void historial_retornaTransaccionesDelCliente() throws Exception {
        mockMvc.perform(get("/api/clientes/1/transacciones").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.transacciones").isArray());
    }

    @Test
    void historial_clienteNoExiste_retorna404() throws Exception {
        mockMvc.perform(get("/api/clientes/999/transacciones").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("RECURSO_NO_ENCONTRADO"));
    }

    @Test
    void suscribir_sinClienteId_retorna400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("fondoId", 1));
        mockMvc.perform(post("/api/suscripciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
