package com.srushti.legaldoc.controller;

import com.srushti.legaldoc.service.DocumentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final DocumentService documentService;

    public HomeController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        int docCount = documentService.getAllDocuments().size();
        model.addAttribute("docCount", docCount);
        return "layout";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/help")
    public String help() {
        return "help";
    }
}


