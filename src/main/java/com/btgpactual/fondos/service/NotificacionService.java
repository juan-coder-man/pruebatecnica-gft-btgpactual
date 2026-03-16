package com.btgpactual.fondos.service;

import com.btgpactual.fondos.model.PreferenciaNotificacion;

public interface NotificacionService {

    void enviarNotificacionSuscripcion(
            PreferenciaNotificacion preferencia,
            String destino,
            String nombreFondo,
            Long monto);
}
