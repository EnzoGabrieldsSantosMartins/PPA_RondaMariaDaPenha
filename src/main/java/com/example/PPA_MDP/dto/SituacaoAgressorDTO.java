package com.example.PPA_MDP.dto;

import java.util.List;

import com.example.PPA_MDP.model.MedidaProtetiva;

public record SituacaoAgressorDTO(
        Long agressorId,
        String nome,
        boolean possuiMedidaAtiva,
        long medidasAtivas,
        long totalDescumprimentos,
        List<MedidaProtetiva> medidas) {
}
