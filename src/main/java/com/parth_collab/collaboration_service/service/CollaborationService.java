package com.parth_collab.collaboration_service.service;

import com.parth_collab.collaboration_service.model.DocOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core service for handling real-time document operations.
 * Each document has its own event stream for collaboration.
 */
@Slf4j
@Service
public class CollaborationService {

    // Each document ID -> stream of operations
    private final Map<String, Sinks.Many<DocOperation>> documentStreams = new ConcurrentHashMap<>();

    /**
     * Publish a new document operation (from one user)
     */
    public void publishOperation(DocOperation operation) {
        log.debug("Received operation for document {} from user {}", operation.getDocumentId(), operation.getUserId());

        // Get or create a sink (multicast publisher) for this document
        Sinks.Many<DocOperation> sink = documentStreams.computeIfAbsent(
                operation.getDocumentId(),
                id -> Sinks.many().multicast().onBackpressureBuffer()
        );

        // Emit event to all subscribers
        sink.tryEmitNext(operation);
    }

    /**
     * Subscribe to all updates for a given document
     */
    public Flux<DocOperation> subscribe(String documentId) {
        Sinks.Many<DocOperation> sink = documentStreams.computeIfAbsent(
                documentId,
                id -> Sinks.many().multicast().onBackpressureBuffer()
        );

        return sink.asFlux();
    }
}

