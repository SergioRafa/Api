package com.VooTime_Backend.Api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * DTO para mapeamento da resposta da API StormGlass.
 * Mapeia os dados meteorológicos globais (NOAA) para o sistema VooTime.
 */
@Data
public class StormGlassResponseDTO {

    @JsonProperty("hours")
    private List<WeatherData> hours;

    @Data
    public static class WeatherData {
        private String time;

        @JsonProperty("airTemperature")
        private ValueData airTemperature; // Temperatura do ar (Celsius)

        @JsonProperty("windSpeed")
        private ValueData windSpeed;      // Velocidade do vento (m/s)

        @Data
        public static class ValueData {
            /**
             * Valor fornecido pela NOAA (National Oceanic and Atmospheric Administration).
             */
            private Double noaa;
        }
    }
}