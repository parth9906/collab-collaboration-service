package com.parth_collab.collaboration_service.websocket;

import com.parth_collab.collaboration_service.security.JwtAuthFilter;
import com.parth_collab.collaboration_service.service.CollaborationService;
import com.parth_collab.collaboration_service.service.DocumentPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter;
import org.springframework.context.annotation.Bean;

@Configuration
@EnableWebFlux
@RequiredArgsConstructor
public class WebSocketConfig implements WebFluxConfigurer {

    @Bean
    public WebSocketHandlerAdapter handlerAdapter() {
        return new WebSocketHandlerAdapter();
    }

    @Bean
    public CollabWebSocketHandler collabWebSocketHandler(JwtAuthFilter jwtAuthFilter, DocumentPermissionService permissionService, CollaborationService collaborationService) {
        return new CollabWebSocketHandler(jwtAuthFilter, permissionService, collaborationService);
    }
}
