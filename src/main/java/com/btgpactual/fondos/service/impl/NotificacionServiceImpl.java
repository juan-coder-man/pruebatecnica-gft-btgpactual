package com.btgpactual.fondos.service.impl;

import com.btgpactual.fondos.model.PreferenciaNotificacion;
import com.btgpactual.fondos.service.NotificacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificacionServiceImpl implements NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionServiceImpl.class);

    @Override
    public void enviarNotificacionSuscripcion(
            PreferenciaNotificacion preferencia,
            String destino,
            String nombreFondo,
            Long monto) {
        if (preferencia == null) {
            preferencia = PreferenciaNotificacion.EMAIL;
        }
        if (PreferenciaNotificacion.EMAIL.equals(preferencia)) {
            log.info("Notificación por EMAIL enviada a {}: suscripción al fondo {} por monto {} COP", destino, nombreFondo, monto);
        } else {
            log.info("Notificación por SMS enviada a {}: suscripción al fondo {} por monto {} COP", destino, nombreFondo, monto);
        }
    }
}
