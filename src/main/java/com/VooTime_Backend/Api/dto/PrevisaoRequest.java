package com.VooTime_Backend.Api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para captura de dados de entrada do Dashboard.
 * Utiliza Lombok para redução de boilerplate e Jakarta para validação.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrevisaoRequest {

    @NotBlank(message = "A companhia aérea é obrigatória.")
    private String companhia;

    @NotBlank(message = "O aeroporto de origem é obrigatório.")
    private String origem;

    @NotBlank(message = "O aeroporto de destino é obrigatório.")
    private String destino;

    @NotBlank(message = "A data e hora de partida são obrigatórias (formato ISO: yyyy-MM-dd'T'HH:mm:ss).")
    private String dataPartida;

    @NotNull(message = "A distância em KM é obrigatória.")
    private Double distanciaKm;
}