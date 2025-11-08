package com.example.spring_ai_mcp.controller;

// controller/FinanceAdvisorController.java

import com.example.spring_ai_mcp.service.FinanceAdvisorService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/advisor")
public class FinanceAdvisorController {

    private final FinanceAdvisorService service;

    public FinanceAdvisorController(FinanceAdvisorService service) {
        this.service = service;
    }

    @PostMapping("/query")
    public String query(@RequestBody Map<String, String> request) {
        return service.handleUserQuery(request.get("userQuery"));
    }
}
