package com.VooTime_Backend.Api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO padronizado para retorno de erros da API.
 * Garante que o Frontend receba mensagens claras em caso de falhas.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String message;

    /**
     * Mapa contendo os detalhes dos erros (ex: "campo": "mensagem de erro").
     * Ideal para capturar falhas de validação do @NotBlank e @NotNull.
     */
    private Map<String, String> errors;
}