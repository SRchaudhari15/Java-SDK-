package com.srushti.legaldoc.service;

import com.srushti.legaldoc.entity.Clause;
import com.srushti.legaldoc.entity.Document;
import com.srushti.legaldoc.repository.ClauseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ClauseExtractionService {

    private final ClauseRepository clauseRepository;

    public ClauseExtractionService(ClauseRepository clauseRepository) {
        this.clauseRepository = clauseRepository;
    }

    @Transactional
    public void extractClauses(Document document) {
        String text = document.getFullText();
        if (text == null || text.isBlank()) {
            return;
        }

        // Clear existing clauses for re-analysis
        List<Clause> existing = clauseRepository.findByDocument(document);
        clauseRepository.deleteAll(existing);

        String[] sentences = text.split("(?<=[.!?])\\s+");
        for (String sentence : sentences) {
            String trimmed = sentence.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String lower = trimmed.toLowerCase();
            if (containsAny(lower, "confidential", "confidentiality", "non-disclosure", "non disclosure", "keep secret")) {
                saveClause(document, "CONFIDENTIALITY", trimmed);
            }
            if (containsAny(lower, "terminate", "termination", "notice period", "end this agreement", "may be terminated")) {
                saveClause(document, "TERMINATION", trimmed);
            }
            if (containsAny(lower, "payment", "stipend", "salary", "fees", "compensation", "remuneration")) {
                saveClause(document, "PAYMENT", trimmed);
            }
            if (containsAny(lower, "duration", "valid for", "term of this agreement", "effective until", "for a period of")) {
                saveClause(document, "DURATION", trimmed);
            }
            if (containsAny(lower, "non-compete", "non compete", "compete with", "not work for competitors")) {
                saveClause(document, "NON_COMPETE", trimmed);
            }
        }
    }

    private boolean containsAny(String text, String... keywords) {
        for (String k : keywords) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }

    private void saveClause(Document document, String type, String content) {
        Clause clause = new Clause();
        clause.setClauseType(type);
        clause.setContent(content);
        clause.setDocument(document);
        clauseRepository.save(clause);
    }

    public String calculateRiskLevel(Document document) {
        List<Clause> clauses = document.getClauses();
        if (clauses == null || clauses.isEmpty()) {
            return "HIGH";
        }
        Set<String> presentTypes = new HashSet<>();
        for (Clause clause : clauses) {
            if (clause.getClauseType() != null) {
                presentTypes.add(clause.getClauseType().toUpperCase());
            }
        }

        int importantCount = 0;
        if (presentTypes.contains("CONFIDENTIALITY")) {
            importantCount++;
        }
        if (presentTypes.contains("TERMINATION")) {
            importantCount++;
        }
        if (presentTypes.contains("PAYMENT")) {
            importantCount++;
        }

        if (importantCount == 3) {
            return "LOW";
        } else if (importantCount == 2) {
            return "MEDIUM";
        } else {
            return "HIGH";
        }
    }
}


