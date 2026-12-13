package com.manoamano.mano_a_mano.chat;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

    private final ChatService chatService;
    private final ChatAccesoService acceso;

    public ChatWebSocketController(ChatService chatService, ChatAccesoService acceso) {
        this.chatService = chatService;
        this.acceso = acceso;
    }

    // El cliente envia a /app/chat/{id}; el resultado se reparte a todos los suscritos a /topic/chat/{id}
    @MessageMapping("/chat/{servicioId}")
    @SendTo("/topic/chat/{servicioId}")
    public MensajeSalida recibir(@DestinationVariable Long servicioId, MensajeEntrada entrada, Principal principal) {
        acceso.verificar(servicioId, principal.getName());
        return chatService.enviar(servicioId, principal.getName(), entrada.contenido());
    }
}