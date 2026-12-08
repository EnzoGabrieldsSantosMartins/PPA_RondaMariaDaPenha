package com.example.PPA_MDP.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.PPA_MDP.model.Agressor;

public interface AgressorRepository extends JpaRepository<Agressor, Long> {
    List<Agressor> findByNomeContainingIgnoreCase(String nomeBusca);
    Optional<Agressor> findByCpf(String cpf);
}
