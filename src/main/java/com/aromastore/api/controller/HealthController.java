package com.aromastore.api.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> verificarStatus() {
        return Map.of(
            "aplicacao", "AromaStore API",
            "status", "ONLINE",
            "mensagem", "Sistema de velas aromaticas funcionando!"
        );
    }
}
