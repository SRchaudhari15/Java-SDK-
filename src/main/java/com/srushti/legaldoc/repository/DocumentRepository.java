package com.srushti.legaldoc.repository;

import com.srushti.legaldoc.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByTitleContainingIgnoreCase(String keyword);

    List<Document> findByDocTypeIgnoreCase(String docType);
}


