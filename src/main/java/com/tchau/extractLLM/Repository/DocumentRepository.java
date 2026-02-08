package com.tchau.extractLLM.Repository;


import com.tchau.extractLLM.Entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<DocumentEntity, UUID> {}