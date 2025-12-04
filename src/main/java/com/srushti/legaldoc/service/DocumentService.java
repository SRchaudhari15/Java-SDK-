package com.srushti.legaldoc.service;

import com.srushti.legaldoc.dto.DocumentFormDto;
import com.srushti.legaldoc.entity.Document;
import com.srushti.legaldoc.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ClauseExtractionService clauseExtractionService;

    public DocumentService(DocumentRepository documentRepository,
                           ClauseExtractionService clauseExtractionService) {
        this.documentRepository = documentRepository;
        this.clauseExtractionService = clauseExtractionService;
    }

    @Transactional
    public Document createDocument(DocumentFormDto dto) {
        Document document = new Document();
        document.setTitle(dto.getTitle());
        document.setDocType(dto.getDocType());
        document.setPartyName(dto.getPartyName());
        document.setFullText(dto.getFullText());
        document.setCreatedAt(LocalDateTime.now());

        Document saved = documentRepository.save(document);

        // Extract clauses and calculate risk
        clauseExtractionService.extractClauses(saved);

        // Reload with clauses
        Document reloaded = documentRepository.findById(saved.getId())
                .orElseThrow(() -> new IllegalStateException("Document not found after save"));

        String risk = clauseExtractionService.calculateRiskLevel(reloaded);
        reloaded.setRiskLevel(risk);

        return documentRepository.save(reloaded);
    }

    @Transactional(readOnly = true)
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Document getDocumentById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with id " + id));
    }

    @Transactional(readOnly = true)
    public List<Document> searchByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllDocuments();
        }
        return documentRepository.findByTitleContainingIgnoreCase(keyword.trim());
    }
}


