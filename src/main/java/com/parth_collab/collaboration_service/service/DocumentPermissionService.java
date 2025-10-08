package com.parth_collab.collaboration_service.service;

import com.parth_collab.collaboration_service.dto.DocumentResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


@Service
public class DocumentPermissionService {

    private final WebClient webClient = WebClient.create("http://localhost:9092/api/document");

    public Mono<Boolean> hasAccess(String userId, String documentId) {
        return webClient.get()
                .uri("/{id}", documentId)
                .retrieve()
                .bodyToMono(DocumentResponse.class)
                .map(doc -> doc.getOwnerId().equals(userId) || doc.getCollaborators().contains(userId))
                .onErrorReturn(false);
    }
}


