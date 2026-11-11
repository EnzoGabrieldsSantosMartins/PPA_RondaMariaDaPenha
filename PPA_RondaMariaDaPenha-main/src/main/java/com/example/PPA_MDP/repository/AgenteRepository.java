package com.example.PPA_MDP.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.Agente;

public interface AgenteRepository extends JpaRepository<Agente, Long> {
    Optional<Agente> findByMatricula(String matricula);
}
