package com.VooTime_Backend.Api.dto;

import org.springframework.web.reactive.function.client.WebClient;

import java.time.format.DateTimeFormatter;



import com.VooTime_Backend.Api.dto.ClimaResponseDTO;
import com.VooTime_Backend.Api.dto.StormGlassResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ClimaService {
    /**
     * Service especializado em dados meteorológicos.
     * Integração com StormGlass API e suporte a Modo Demo para resiliência.
     */
    @Service
    public class ClimaService {

        // Altere para false apenas se tiver créditos na API e internet estável
        private static final boolean MODO_DEMO = true;

        @Value("${app.integration.clima.url}")
        private String climaApiUrl;

        @Value("${app.integration.clima.key}")
        private String climaApiKey;

        @Value("${app.integration.clima.coords.gig-lat}")
        private double gigLat;

        @Value("${app.integration.clima.coords.gig-lon}")
        private double gigLon;

        private final WebClient webClient;
        private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

        public ClimaService() {
            this.webClient = WebClient.create();
        }

        public ClimaResponseDTO buscarClima(String codigoIata, String dataHora) {
            double lat;
            double lon;
            String iata = codigoIata.toUpperCase();

            // 1. Mapeamento Geográfico dos Hubs (Estratégia sugerida pela mentora)
            switch (iata) {
                case "GIG": lat = gigLat; lon = gigLon; break;
                case "GRU": lat = -23.4356; lon = -46.4731; break;
                case "CGH": lat = -23.6273; lon = -46.6565; break;
                case "BSB": lat = -15.8692; lon = -47.9172; break;
                case "SSA": lat = -12.9086; lon = -38.3225; break;
                case "REC": lat = -8.1264; lon = -34.9228; break;
                case "FOR": lat = -3.7763; lon = -38.5326; break;
                case "CWB": lat = -25.5317; lon = -49.1744; break;
                case "POA": lat = -29.9939; lon = -51.1711; break;
                case "MAO": lat = -3.0357; lon = -60.0506; break;
                default:   lat = -23.4356; lon = -46.4731; break; // Default para GRU
            }

            if (MODO_DEMO) {
                return gerarClimaSimulado(iata);
            }

            return executarChamadaReal(lat, lon, dataHora, iata);
        }

        private ClimaResponseDTO executarChamadaReal(double lat, double lon, String dataHora, String iata) {
            String isoTime;
            try {
                LocalDateTime parsedDateTime = LocalDateTime.parse(dataHora, ISO_FORMATTER);
                isoTime = parsedDateTime.format(ISO_FORMATTER) + "Z";
            } catch (Exception e) {
                isoTime = LocalDateTime.now().format(ISO_FORMATTER) + "Z";
            }

            try {
                String uri = String.format(Locale.US, "%s?lat=%.2f&lng=%.2f&params=airTemperature,windSpeed&start=%s&end=%s",
                        climaApiUrl, lat, lon, isoTime, isoTime);

                StormGlassResponseDTO apiResponse = webClient.get()
                        .uri(uri)
                        .header("Authorization", climaApiKey)
                        .retrieve()
                        .bodyToMono(StormGlassResponseDTO.class)
                        .block();

                if (apiResponse != null && apiResponse.getHours() != null && !apiResponse.getHours().isEmpty()) {
                    StormGlassResponseDTO.WeatherData data = apiResponse.getHours().get(0);
                    double temp = data.getAirTemperature().getNoaa();
                    double wind = data.getWindSpeed().getNoaa() * 3.6; // Conversão m/s para km/h
                    return new ClimaResponseDTO(temp, 0.0, "Real", wind);
                }
                return new ClimaResponseDTO(25.0, 60.0, "Fallback", 10.0);

            } catch (Exception e) {
                System.err.println("Erro StormGlass, acionando simulado: " + e.getMessage());
                return gerarClimaSimulado(iata);
            }
        }

        private ClimaResponseDTO gerarClimaSimulado(String iata) {
            double temp, wind;
            switch (iata) {
                case "MAO": temp = 31.2; wind = 4.5; break;
                case "CWB": temp = 17.5; wind = 14.2; break;
                case "SSA": temp = 28.8; wind = 19.5; break;
                case "POA": temp = 21.3; wind = 11.8; break;
                case "BSB": temp = 26.0; wind = 9.0; break;
                default:    temp = 24.5; wind = 8.0; break;
            }
            return new ClimaResponseDTO(temp, 0.0, "Simulado", wind);
        }
    }
}
