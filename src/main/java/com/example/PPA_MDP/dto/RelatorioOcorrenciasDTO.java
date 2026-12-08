package com.example.PPA_MDP.dto;

import java.time.LocalDate;
import java.util.Map;

import com.example.PPA_MDP.model.enums.TipoOcorrencia;

public record RelatorioOcorrenciasDTO(
        LocalDate inicio,
        LocalDate fim,
        long totalOcorrencias,
        Map<TipoOcorrencia, Long> porTipo) {
}
