package com.tchau.extractLLM.controllers;


import com.tchau.extractLLM.service.DocumentService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadDocument(@RequestPart("file") MultipartFile file) throws IOException {
        UUID id = service.uploadPdf(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FileSystemResource> downloadDocument(@PathVariable UUID id) {
        var meta = service.meta(id);
        var path = service.resolveFile(meta);

        FileSystemResource resource = new FileSystemResource(path);
        if (!resource.exists()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + meta.getFilename() + "\"")
                .contentLength(meta.getSizeBytes())
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<FileSystemResource> deleteDocument(@PathVariable UUID id) {

        service.deleteFile(id);
        return ResponseEntity.noContent().build();

    }
}
