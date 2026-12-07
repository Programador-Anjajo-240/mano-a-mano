package com.manoamano.mano_a_mano.chat;

public record MensajeSalida(Long id, Long remitenteId, String remitente, String contenido, boolean moderado, String hora) {
}