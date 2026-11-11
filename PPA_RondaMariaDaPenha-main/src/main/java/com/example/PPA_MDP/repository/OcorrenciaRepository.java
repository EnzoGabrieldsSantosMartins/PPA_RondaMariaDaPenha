package com.example.PPA_MDP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.Ocorrencia;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {
    List<Ocorrencia> findByRondaVitimaId(Long vitimaId);
}
