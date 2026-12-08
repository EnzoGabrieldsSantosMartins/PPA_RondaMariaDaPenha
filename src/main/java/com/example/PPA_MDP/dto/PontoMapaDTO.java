package com.example.PPA_MDP.dto;

import java.time.LocalDateTime;

public record PontoMapaDTO(String tipo, Long id, Long rondaId, LocalDateTime dataHora,
                           Double latitude, Double longitude) {}
