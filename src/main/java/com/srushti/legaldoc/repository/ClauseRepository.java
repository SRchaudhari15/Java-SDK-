package com.srushti.legaldoc.repository;

import com.srushti.legaldoc.entity.Clause;
import com.srushti.legaldoc.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClauseRepository extends JpaRepository<Clause, Long> {

    List<Clause> findByDocument(Document document);

    List<Clause> findByClauseTypeIgnoreCase(String clauseType);
}


