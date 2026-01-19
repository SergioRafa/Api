package com.VooTime_Backend.Api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída que retorna a análise final para o Dashboard.
 * Utiliza Lombok para eliminar código repetitivo e facilitar a criação de objetos.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrevisaoResponse {

    private String previsao;
    private Double probabilidade;
    private Double temp_celsius;
    private Double vento_kmh;

    /**
     * Indica se o processamento foi via IA (Real) ou Fallback (Simulado).
     */
    private String status_processamento;
}