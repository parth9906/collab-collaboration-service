package com.parth_collab.collaboration_service.websocket;

import com.parth_collab.collaboration_service.model.DocOperation;
import com.parth_collab.collaboration_service.security.JwtAuthFilter;
import com.parth_collab.collaboration_service.service.CollaborationService;
import com.parth_collab.collaboration_service.service.DocumentPermissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.reactive.socket.WebSocketMessage;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@RequiredArgsConstructor
@Component
public class CollabWebSocketHandler implements WebSocketHandler {

    private final JwtAuthFilter jwtAuthFilter;
    private final DocumentPermissionService permissionService;
    private final CollaborationService collaborationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        String token = extractToken(session);

        return jwtAuthFilter.validateTokenAndGetUserId(token)
                .flatMap(userId -> authorizeAndConnect(session, userId))
                .switchIfEmpty(session.close());
    }

    private Mono<Void> authorizeAndConnect(WebSocketSession session, String userId) {
        return session.receive()
                .map(WebSocketMessage::getPayloadAsText)
                .map(this::deserialize)
                .flatMap(op -> {
                    op.setUserId(userId);
                    return permissionService.hasAccess(userId, op.getDocumentId())
                            .flatMap(hasAccess -> {
                                if (hasAccess) {
                                    collaborationService.publishOperation(op);
                                    return Mono.empty();
                                } else {
                                    return Mono.empty();
                                }
                            });
                })
                .thenMany(broadcastToClient(session))
                .then();
    }

    private Flux<WebSocketMessage> broadcastToClient(WebSocketSession session) {
        // Example: subscribe to a single document for now
        String documentId = "doc_123"; // this should come from client handshake or payload
        return collaborationService.subscribe(documentId)
                .map(this::serialize)
                .map(session::textMessage);
    }

    private DocOperation deserialize(String json) {
        try {
            return objectMapper.readValue(json, DocOperation.class);
        } catch (Exception e) {
            throw new RuntimeException("Invalid JSON payload", e);
        }
    }

    private String serialize(DocOperation op) {
        try {
            return objectMapper.writeValueAsString(op);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String extractToken(WebSocketSession session) {
        String header = session.getHandshakeInfo().getHeaders().getFirst("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}

