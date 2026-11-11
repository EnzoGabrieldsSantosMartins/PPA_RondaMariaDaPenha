package com.example.PPA_MDP.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.Ronda;

public interface RondaRepository extends JpaRepository<Ronda, Long> {
    List<Ronda> findByVitimaId(Long vitimaId);
    List<Ronda> findByAgenteId(Long agenteId);
    List<Ronda> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);
}
