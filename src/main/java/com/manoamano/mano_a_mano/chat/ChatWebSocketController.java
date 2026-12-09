package com.manoamano.mano_a_mano.chat;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

    private final ChatService chatService;

    public ChatWebSocketController(ChatService chatService) {
        this.chatService = chatService;
    }

    // El cliente envia a /app/chat/{id}; el resultado se reparte a todos los suscritos a /topic/chat/{id}
    @MessageMapping("/chat/{servicioId}")
    @SendTo("/topic/chat/{servicioId}")
    public MensajeSalida recibir(@DestinationVariable Long servicioId, MensajeEntrada entrada, Principal principal) {
        return chatService.enviar(servicioId, principal.getName(), entrada.contenido());
    }
}