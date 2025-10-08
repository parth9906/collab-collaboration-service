package com.parth_collab.collaboration_service.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocOperation {
    private String documentId;
    private String userId;
    private String operation; // Could be JSON or CRDT op
    private long timestamp;
}

