package com.btgpactual.fondos.service;

import com.btgpactual.fondos.dto.HistorialResponse;
import com.btgpactual.fondos.dto.SuscripcionRequest;
import com.btgpactual.fondos.dto.TransaccionResponse;

public interface SuscripcionService {

    TransaccionResponse suscribir(SuscripcionRequest request);

    TransaccionResponse cancelar(Long clienteId, String transaccionId);

    HistorialResponse obtenerHistorial(Long clienteId);
}
