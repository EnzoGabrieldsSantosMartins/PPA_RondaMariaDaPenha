package com.example.PPA_MDP.dto;

import java.time.LocalDateTime;

public record DescumprimentoRequest(
        Long medidaProtetivaId,
        Long ocorrenciaId,
        String descricao,
        LocalDateTime dataHora) {
}
