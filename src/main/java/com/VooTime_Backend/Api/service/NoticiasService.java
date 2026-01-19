package com.VooTime_Backend.Api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Service responsável por analisar eventos externos e tráfego urbano.
 * Integração planejada com NewsAPI / Google Maps.
 */
@Service
public class NoticiasService {

    private final String noticiasApiUrl;
    private final WebClient webClient;

    public NoticiasService(@Value("${app.integration.noticias.url}") String noticiasApiUrl) {
        this.noticiasApiUrl = noticiasApiUrl;
        this.webClient = WebClient.create();
    }

    /**
     * Verifica riscos de tráfego para os hubs mapeados.
     */
    public boolean buscarTransitoCritico(String codigoIata) {
        try {
            String iata = codigoIata.toUpperCase();
            System.out.println("[NOTÍCIAS] Analisando arredores do aeroporto: " + iata);

            // Simulação Estratégica para a Demo:
            // Vamos colocar trânsito em São Paulo e Rio para mostrar a IA reagindo
            switch (iata) {
                case "GRU":
                case "CGH":
                    System.out.println("⚠️ ALERTA: Congestionamento crítico na Rod. Hélio Smidt / Washington Luís.");
                    return true;
                case "GIG":
                    System.out.println("⚠️ ALERTA: Manifestação ou acidente na Linha Vermelha detectado.");
                    return true;
                case "SSA":
                    // Exemplo de como você pode variar a demo
                    return false;
                default:
                    return false;
            }

        } catch (Exception e) {
            System.err.println("❌ Erro no NoticiasService: " + e.getMessage());
            return false; // Fallback: Não bloqueia o check-in do usuário
        }
    }
}