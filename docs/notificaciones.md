# Cómo enviar una notificación (para todos los módulos)

Inyecta `NotificacionService` y llama:

```java
notificacionService.notificar(
    usuarioDestino,                      // objeto Usuario que recibe el aviso
    TipoNotificacion.NUEVA_COTIZACION,   // tipo del evento
    "El técnico respondió tu solicitud", // mensaje visible
    "/cliente/cotizaciones/12"           // enlace al hacer clic (o null)
);
```

Guarda el aviso en la web y envía el correo automáticamente.

| Evento | Tipo | Quién llama |
|---|---|---|
| Técnico responde cotización | `NUEVA_COTIZACION` | Contratación |
| Nuevo mensaje en el chat | `MENSAJE_CHAT` | Comunicación |
| Pago aprobado | `PAGO_CONFIRMADO` | Pagos |
| Cita cambiada | `CITA_REPROGRAMADA` | Contratación |