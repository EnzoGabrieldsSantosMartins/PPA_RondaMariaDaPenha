package com.example.PPA_MDP.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.Vitima;

public interface VitimaRepository extends JpaRepository<Vitima, Long> {
    List<Vitima> findByNomeContainingIgnoreCase(String nomeBusca);
    Optional<Vitima> findByCpf(String cpf);
}
