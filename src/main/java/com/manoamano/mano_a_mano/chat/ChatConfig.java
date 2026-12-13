package com.manoamano.mano_a_mano.chat;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.security.Principal;

@Configuration
@EnableWebSocketMessageBroker
public class ChatConfig implements WebSocketMessageBrokerConfigurer {

    private static final String PREFIJO_SALA = "/topic/chat/";

    private final ChatAccesoService acceso;

    public ChatConfig(ChatAccesoService acceso) {
        this.acceso = acceso;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-chat");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor acc = StompHeaderAccessor.wrap(message);
                StompCommand cmd = acc.getCommand();
                String destino = acc.getDestination();

                // Nadie puede publicar directo en una sala: se saltaria la moderacion
                if (StompCommand.SEND.equals(cmd) && destino != null && destino.startsWith("/topic")) {
                    throw new AccessDeniedException("No se puede publicar directamente en una sala");
                }
                // Solo se puede escuchar la sala de un servicio en el que se participa
                if (StompCommand.SUBSCRIBE.equals(cmd)) {
                    Principal user = acc.getUser();
                    if (user == null || destino == null || !destino.startsWith(PREFIJO_SALA)) {
                        throw new AccessDeniedException("Suscripcion no permitida");
                    }
                    try {
                        Long servicioId = Long.valueOf(destino.substring(PREFIJO_SALA.length()));
                        acceso.verificar(servicioId, user.getName());
                    } catch (NumberFormatException e) {
                        throw new AccessDeniedException("Sala no valida");
                    }
                }
                return message;
            }
        });
    }
}