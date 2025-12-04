package com.srushti.legaldoc.controller;

import com.srushti.legaldoc.dto.DocumentFormDto;
import com.srushti.legaldoc.entity.Document;
import com.srushti.legaldoc.service.DocumentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public String listDocuments(@RequestParam(name = "keyword", required = false) String keyword,
                                Model model) {
        List<Document> documents = (keyword == null || keyword.isBlank())
                ? documentService.getAllDocuments()
                : documentService.searchByKeyword(keyword);
        model.addAttribute("documents", documents);
        model.addAttribute("keyword", keyword);
        return "documents";
    }

    @GetMapping("/new")
    public String showNewForm(Model model) {
        model.addAttribute("documentForm", new DocumentFormDto());
        return "document-form";
    }

    @PostMapping
    public String createDocument(@ModelAttribute("documentForm") DocumentFormDto documentFormDto) {
        documentService.createDocument(documentFormDto);
        return "redirect:/documents";
    }

    @GetMapping("/{id}")
    public String viewDocument(@PathVariable Long id, Model model) {
        Document document = documentService.getDocumentById(id);
        model.addAttribute("document", document);
        model.addAttribute("clauses", document.getClauses());
        return "document-view";
    }
}


