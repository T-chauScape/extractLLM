package com.tchau.extractLLM.service;


import com.tchau.extractLLM.Entity.DocumentEntity;
import com.tchau.extractLLM.Repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository repo;
    private final Path baseDir;

    public DocumentService(DocumentRepository repo,
                           @Value("${app.storage.base-dir}") String baseDir) {
        this.repo = repo;
        this.baseDir = Paths.get(baseDir).toAbsolutePath().normalize();
    }

    @Transactional
    public UUID uploadPdf(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Arquivo vazio.");
        if (!"application/pdf".equalsIgnoreCase(file.getContentType()))
            throw new IllegalArgumentException("Somente PDF é permitido.");

        // limite simples (ajuste)
        long max = 20L * 1024 * 1024;
        if (file.getSize() > max) throw new IllegalArgumentException("PDF excede 20MB.");

        UUID id = UUID.randomUUID();
        String relative = "pdfs/" + id + ".pdf";

        Path target = baseDir.resolve(relative).normalize();
        if (!target.startsWith(baseDir)) throw new IllegalArgumentException("Caminho inválido.");

        Files.createDirectories(target.getParent());

        // escrita atômica: grava tmp e move
        Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
        }
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

        DocumentEntity doc = new DocumentEntity();
        doc.setId(id);
        doc.setFilename(sanitize(file.getOriginalFilename()));
        doc.setContentType("application/pdf");
        doc.setSizeBytes(file.getSize());
        doc.setStoragePath(relative);

        repo.save(doc);
        return id;
    }

    public void deleteFile(UUID id){

        DocumentEntity doc = repo.findById(id).orElse(null);
        if (doc == null) return;

        Path target = resolveFile(doc);
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        repo.delete(doc);

    }

    public DocumentEntity meta(UUID id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Documento não encontrado."));
    }

    public Path resolveFile(DocumentEntity doc) {
        Path p = baseDir.resolve(doc.getStoragePath()).normalize();
        if (!p.startsWith(baseDir)) throw new IllegalArgumentException("Caminho inválido.");
        return p;
    }

    private String sanitize(String name) {
        if (name == null || name.isBlank()) return "document.pdf";
        return name.replaceAll("[\\r\\n\\t]", "_").replaceAll("[\\\\/]", "_");
    }
}