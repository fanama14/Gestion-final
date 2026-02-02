package com.gestion.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuration WebSocket pour les mises à jour temps réel
 * Permet de pousser les changements de stock vers les clients connectés
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Préfixe pour les destinations auxquelles les clients peuvent s'abonner
        config.enableSimpleBroker("/topic");
        // Préfixe pour les destinations vers lesquelles les clients envoient des messages
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Point de connexion WebSocket avec fallback SockJS
        registry.addEndpoint("/ws-stock")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
