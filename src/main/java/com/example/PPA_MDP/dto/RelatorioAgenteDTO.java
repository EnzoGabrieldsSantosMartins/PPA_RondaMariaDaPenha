package com.example.PPA_MDP.dto;

import java.time.LocalDate;

public record RelatorioAgenteDTO(
        Long agenteId,
        String nome,
        String matricula,
        LocalDate inicio,
        LocalDate fim,
        long totalRondas,
        long rondasConcluidas,
        long visitasPreventivas,
        long ocorrenciasRegistradas) {
}
