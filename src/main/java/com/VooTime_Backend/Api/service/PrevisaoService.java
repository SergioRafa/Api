package com.VooTime_Backend.Api.service;

import com.VooTime_Backend.Api.dto.ClimaResponseDTO;
import com.VooTime_Backend.Api.dto.PrevisaoRequest;
import com.VooTime_Backend.Api.dto.PrevisaoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Motor principal do VooTime.
 * Orquestra Clima, Trânsito e Inteligência Artificial.
 */
@Service
public class PrevisaoService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final String mlApiUrl;
    private final double thresholdProb;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final ClimaService climaService;
    private final NoticiasService noticiasService;

    public PrevisaoService(
            ClimaService climaService,
            NoticiasService noticiasService,
            @Value("${app.integration.ml.url}") String mlApiUrl,
            @Value("${app.integration.ml.threshold-prob}") double thresholdProb) {
        this.webClient = WebClient.create();
        this.objectMapper = new ObjectMapper();
        this.climaService = climaService;
        this.noticiasService = noticiasService;
        this.mlApiUrl = mlApiUrl;
        this.thresholdProb = thresholdProb;
    }

    public PrevisaoResponse preverAtraso(PrevisaoRequest request) {
        // 1. Coleta de Dados (Clima + Notícias de Trânsito)
        ClimaResponseDTO climaOrigem = climaService.buscarClima(request.getOrigem(), request.getDataPartida());
        boolean trafegoCriticoOrigem = noticiasService.buscarTransitoCritico(request.getOrigem());

        // 2. Engenharia de Atributos (Pre-processamento para IA)
        Map<String, Object> featuresJson = preProcessar(request, climaOrigem, trafegoCriticoOrigem);

        // 3. Predição via Microserviço Python (com Fallback de Segurança)
        Double probabilidade = chamarModeloML(featuresJson);

        // 4. Construção da Resposta usando o padrão Builder
        return PrevisaoResponse.builder()
                .previsao(probabilidade >= this.thresholdProb ? "Atrasado" : "Pontual")
                .probabilidade(probabilidade)
                .temp_celsius(climaOrigem.getTemperaturaC())
                .vento_kmh(climaOrigem.getVelocidadeVentoKmH())
                .status_processamento(probabilidade > 0.35 && !trafegoCriticoOrigem ? "IA_MODEL_V1" : "FALLBACK_LOGIC")
                .build();
    }

    private Double chamarModeloML(Map<String, Object> features) {
        try {
            String requestBody = objectMapper.writeValueAsString(features);

            String mlResponse = webClient.post()
                    .uri(this.mlApiUrl)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(4)) // Impede travamento do sistema
                    .block();

            Map<String, Object> responseMap = objectMapper.readValue(mlResponse, Map.class);
            return Double.valueOf(responseMap.get("probabilidade").toString());

        } catch (Exception e) {
            System.err.println("⚠️ Modo Resiliência: Ativando lógica heurística (Java Fallback).");
            return calcularRiscoHeuristico(features);
        }
    }

    private double calcularRiscoHeuristico(Map<String, Object> f) {
        double risco = 0.10; // Risco base
        if ((double)f.get("vento_kmh") > 25) risco += 0.25;
        if ((double)f.get("trafego_critico") == 1.0) risco += 0.40;
        if ((double)f.get("umidade_perc") > 85) risco += 0.15;
        return Math.min(risco, 0.99);
    }

    private Map<String, Object> preProcessar(PrevisaoRequest request, ClimaResponseDTO clima, boolean trafegoCritico) {
        LocalDateTime dataHora = LocalDateTime.parse(request.getDataPartida(), FORMATTER);
        Map<String, Object> f = new HashMap<>();
        f.put("distancia_km", request.getDistanciaKm());
        f.put("hora_partida", (double)dataHora.getHour());
        f.put("dia_semana", (double)dataHora.getDayOfWeek().getValue());
        f.put("origem_GIG", request.getOrigem().equalsIgnoreCase("GIG") ? 1.0 : 0.0);
        f.put("temp_celsius", clima.getTemperaturaC());
        f.put("umidade_perc", clima.getUmidadeRelativa());
        f.put("vento_kmh", clima.getVelocidadeVentoKmH());
        f.put("trafego_critico", trafegoCritico ? 1.0 : 0.0);
        return f;
    }

    public PrevisaoResponse preverAtrasoComVooReal(String ident) {
        PrevisaoRequest mock = new PrevisaoRequest();
        mock.setOrigem("GIG");
        mock.setDestino("SSA");
        mock.setCompanhia("LATAM");
        mock.setDataPartida(LocalDateTime.now().format(FORMATTER));
        mock.setDistanciaKm(1200.0);
        return preverAtraso(mock);
    }
}