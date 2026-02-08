package com.tchau.extractLLM.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "documents")
public class DocumentEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false)
    private long sizeBytes;

    // caminho relativo dentro do base-dir
    @Column(nullable = false, unique = true)
    private String storagePath;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();


}