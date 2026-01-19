package com.VooTime_Backend.Api.dto;
package com.VooTime_Backend.Api.controller;

import com.VooTime_Backend.Api.service.PrevisaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller principal da API VooTime.
 * Centraliza as requisições de predição e monitoramento de status.
 */
@RestController
@RequestMapping("/api/previsao")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor // Lombok: substitui o construtor manual, injetando o Service automaticamente
public class PrevisaoController {

    private final PrevisaoService previsaoService;

    /**
     * OPÇÃO 1: Entrada Manual via Dashboard
     * Envia os dados para o motor de IA e retorna a probabilidade de atraso.
     */
    @PostMapping("/predict")
    public ResponseEntity<PrevisaoResponse> preverAtraso(@Valid @RequestBody PrevisaoRequest request) {
        // A camada de Service gerencia a integração com Python e Fallback
        PrevisaoResponse response = previsaoService.preverAtraso(request);
        return ResponseEntity.ok(response);
    }

    /**
     * OPÇÃO 2: Entrada Automática via Número do Voo
     * Busca informações de tráfego aéreo em tempo real.
     */
    @GetMapping("/predict/flight/{ident}")
    public ResponseEntity<PrevisaoResponse> preverPorVooReal(@PathVariable String ident) {
        PrevisaoResponse response = previsaoService.preverAtrasoComVooReal(ident);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint de verificação de integridade (Health Check)
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> getStatus() {
        Map<String, String> status = new HashMap<>();
        status.put("api_status", "Online");
        status.put("project_name", "VooTime-Backend");
        status.put("current_time", LocalDateTime.now().toString());
        status.put("environment", "Development/Hackathon");
        return ResponseEntity.ok(status);
    }
}
